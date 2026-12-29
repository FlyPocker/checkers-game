package com.checkers.core;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class GameOverAndBotTest {

    @Nested
    class GameOverTests {

        @Test
        void shouldEndWithWinWhenOpponentLosesLastPiece() {
            Board board = new Board();
            board.placePiece(2, 2, new Piece(PlayerColor.WHITE, PieceType.MAN)); // C3
            board.placePiece(3, 3, new Piece(PlayerColor.BLACK, PieceType.MAN)); // D4 (ostatni czarny)
            CheckersEngine engine = new CheckersEngine(board, PlayerColor.WHITE);

            MoveResult winningMove = engine.applyMove(PlayerColor.WHITE, Move.fromNotation("C3-E5"));
            assertTrue(winningMove.isValid());
            assertEquals(GameStatus.WHITE_WON, winningMove.getStatus());
            assertEquals(GameStatus.WHITE_WON, engine.getGameStatus());
            assertTrue(engine.getLegalMoves().isEmpty());

            // Po zakończeniu gry kolejne ruchy są odrzucane
            assertFalse(engine.applyMove(PlayerColor.BLACK, Move.fromNotation("E5-D4")).isValid());
        }

        @Test
        void shouldEndWithWinWhenOpponentHasNoLegalMoves() {
            Board board = new Board();
            board.placePiece(2, 0, new Piece(PlayerColor.BLACK, PieceType.MAN)); // A3 (zablokowany przez B2 i C1)
            board.placePiece(1, 1, new Piece(PlayerColor.WHITE, PieceType.MAN)); // B2
            board.placePiece(0, 2, new Piece(PlayerColor.WHITE, PieceType.MAN)); // C1
            board.placePiece(0, 6, new Piece(PlayerColor.WHITE, PieceType.MAN)); // G1 (wykona ruch kończący turę)
            CheckersEngine engine = new CheckersEngine(board, PlayerColor.WHITE);

            MoveResult result = engine.applyMove(PlayerColor.WHITE, Move.fromNotation("G1-H2"));
            assertTrue(result.isValid());
            assertEquals(GameStatus.WHITE_WON, result.getStatus());
            assertEquals(GameStatus.WHITE_WON, engine.getGameStatus());
        }

        @Test
        void shouldDrawAfter15ConsecutiveKingOnlyMovesPerSide() {
            Board board = new Board();
            // Dwie rozłączne przekątne (bez możliwości bicia) i różne długości cykli (3 i 4),
            // żeby nie uruchomić wcześniej zasady 3-krotnego powtórzenia pozycji
            board.placePiece(0, 0, new Piece(PlayerColor.WHITE, PieceType.KING)); // A1
            board.placePiece(4, 2, new Piece(PlayerColor.BLACK, PieceType.KING)); // C5
            CheckersEngine engine = new CheckersEngine(board, PlayerColor.WHITE);

            String[] whitePath = {"A1", "B2", "C3"};
            String[] blackPath = {"C5", "D6", "E7", "F8"};

            for (int fullMove = 0; fullMove < 15; fullMove++) {
                String wFrom = whitePath[fullMove % 3];
                String wTo = whitePath[(fullMove + 1) % 3];
                MoveResult wRes = engine.applyMove(PlayerColor.WHITE, Move.fromNotation(wFrom + "-" + wTo));
                assertTrue(wRes.isValid());
                assertEquals(GameStatus.IN_PROGRESS, wRes.getStatus());

                String bFrom = blackPath[fullMove % 4];
                String bTo = blackPath[(fullMove + 1) % 4];
                MoveResult bRes = engine.applyMove(PlayerColor.BLACK, Move.fromNotation(bFrom + "-" + bTo));
                assertTrue(bRes.isValid());

                if (fullMove < 14) {
                    assertEquals(GameStatus.IN_PROGRESS, bRes.getStatus());
                } else {
                    assertEquals(GameStatus.DRAW, bRes.getStatus());
                    assertEquals(GameStatus.DRAW, engine.getGameStatus());
                }
            }
        }

        @Test
        void shouldDrawOnThreefoldRepetition() {
            Board board = new Board();
            board.placePiece(0, 0, new Piece(PlayerColor.WHITE, PieceType.KING)); // A1
            board.placePiece(4, 2, new Piece(PlayerColor.BLACK, PieceType.KING)); // C5
            CheckersEngine engine = new CheckersEngine(board, PlayerColor.WHITE);

            // Cykl 1: wracamy do (WHITE, A1, C5) -> 2. wystąpienie
            assertTrue(engine.applyMove(PlayerColor.WHITE, Move.fromNotation("A1-B2")).isValid());
            assertTrue(engine.applyMove(PlayerColor.BLACK, Move.fromNotation("C5-D6")).isValid());
            assertTrue(engine.applyMove(PlayerColor.WHITE, Move.fromNotation("B2-A1")).isValid());
            MoveResult secondTime = engine.applyMove(PlayerColor.BLACK, Move.fromNotation("D6-C5"));
            assertTrue(secondTime.isValid());
            assertEquals(GameStatus.IN_PROGRESS, secondTime.getStatus());

            // Cykl 2: wracamy do (WHITE, A1, C5) -> 3. wystąpienie => REMIS
            assertTrue(engine.applyMove(PlayerColor.WHITE, Move.fromNotation("A1-B2")).isValid());
            assertTrue(engine.applyMove(PlayerColor.BLACK, Move.fromNotation("C5-D6")).isValid());
            assertTrue(engine.applyMove(PlayerColor.WHITE, Move.fromNotation("B2-A1")).isValid());
            MoveResult thirdTime = engine.applyMove(PlayerColor.BLACK, Move.fromNotation("D6-C5"));
            assertTrue(thirdTime.isValid());
            assertEquals(GameStatus.DRAW, thirdTime.getStatus());
            assertEquals(GameStatus.DRAW, engine.getGameStatus());
        }

        @Test
        void shouldHandleResignationAndBlockFurtherActions() {
            CheckersEngine engine = new CheckersEngine();

            // Czarny może się poddać nawet w turze białego
            MoveResult resign = engine.resign(PlayerColor.BLACK);
            assertTrue(resign.isValid());
            assertEquals(GameStatus.WHITE_WON, resign.getStatus());
            assertEquals(GameStatus.WHITE_WON, engine.getGameStatus());

            // Kolejne poddanie lub ruch muszą zostać odrzucone
            assertFalse(engine.resign(PlayerColor.WHITE).isValid());
            assertFalse(engine.applyMove(PlayerColor.WHITE, Move.fromNotation("A3-B4")).isValid());
        }
    }

    @Nested
    class BotTests {

        @Test
        void shouldPreferPromotionOverRegularMove() {
            Board board = new Board();
            board.placePiece(6, 0, new Piece(PlayerColor.WHITE, PieceType.MAN)); // A7 -> może wejść na B8 (damka)
            board.placePiece(0, 0, new Piece(PlayerColor.WHITE, PieceType.MAN)); // A1 -> zwykły ruch na B2
            board.placePiece(7, 7, new Piece(PlayerColor.BLACK, PieceType.MAN)); // H8
            CheckersEngine engine = new CheckersEngine(board, PlayerColor.WHITE);

            BotStrategy bot = new SmartBotStrategy(new Random(42));
            Move chosen = bot.chooseMove(engine);

            assertEquals(Move.fromNotation("A7-B8"), chosen);
        }

        @Test
        void shouldPreferCapturingEnemyKingOverEnemyManOfEqualLength() {
            Board board = new Board();
            board.placePiece(2, 2, new Piece(PlayerColor.WHITE, PieceType.MAN));  // C3
            board.placePiece(3, 1, new Piece(PlayerColor.BLACK, PieceType.MAN));  // B4 (zwykły pion)
            board.placePiece(3, 3, new Piece(PlayerColor.BLACK, PieceType.KING)); // D4 (damka)
            CheckersEngine engine = new CheckersEngine(board, PlayerColor.WHITE);

            BotStrategy bot = new SmartBotStrategy(new Random(42));
            Move chosen = bot.chooseMove(engine);

            assertEquals(Move.fromNotation("C3-E5"), chosen);
        }

        @Test
        void shouldAlwaysReturnLegalMovesAndReturnNullAfterGameOver() {
            CheckersEngine engine = new CheckersEngine();
            BotStrategy bot = new SmartBotStrategy(new Random(123));

            for (int step = 0; step < 150 && engine.getGameStatus() == GameStatus.IN_PROGRESS; step++) {
                PlayerColor turn = engine.getCurrentTurn();
                Move move = bot.chooseMove(engine);
                assertNotNull(move);
                assertTrue(engine.applyMove(turn, move).isValid());
            }

            if (engine.getGameStatus() == GameStatus.IN_PROGRESS) {
                engine.resign(PlayerColor.WHITE);
            }
            assertNull(bot.chooseMove(engine));
        }
    }
}