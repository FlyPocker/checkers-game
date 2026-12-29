package com.checkers.core;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class MultiCaptureAndKingTest {

    @Nested
    class MultiCaptureAndMaxCaptureTests {

        @Test
        void shouldKeepCapturedPiecesUntilMultiCaptureEndsAndLockActivePiece() {
            Board board = new Board();
            board.placePiece(0, 0, new Piece(PlayerColor.WHITE, PieceType.MAN)); // A1
            board.placePiece(0, 6, new Piece(PlayerColor.WHITE, PieceType.MAN)); // G1 (inny biały pion)
            board.placePiece(1, 1, new Piece(PlayerColor.BLACK, PieceType.MAN)); // B2
            board.placePiece(3, 3, new Piece(PlayerColor.BLACK, PieceType.MAN)); // D4
            board.placePiece(7, 7, new Piece(PlayerColor.BLACK, PieceType.MAN)); // H8 (żeby gra trwała dalej)
            CheckersEngine engine = new CheckersEngine(board, PlayerColor.WHITE);

            // Pierwszy skok: A1-C3 nad B2
            MoveResult firstJump = engine.applyMove(PlayerColor.WHITE, Move.fromNotation("A1-C3"));
            assertTrue(firstJump.isValid());
            assertTrue(firstJump.isCaptureInProgress());
            assertEquals(PlayerColor.WHITE, firstJump.getNextTurn());
            assertEquals(PlayerColor.WHITE, engine.getCurrentTurn());
            // Zasada 5: B2 nadal stoi na planszy do końca sekwencji
            assertEquals('b', firstJump.getBoard().pieceAt(1, 1));

            // W trakcie wielobicia nie można ruszyć innym pionem (G1-H2)
            assertFalse(engine.applyMove(PlayerColor.WHITE, Move.fromNotation("G1-H2")).isValid());

            // Drugi skok: C3-E5 nad D4 (koniec sekwencji)
            MoveResult secondJump = engine.applyMove(PlayerColor.WHITE, Move.fromNotation("C3-E5"));
            assertTrue(secondJump.isValid());
            assertFalse(secondJump.isCaptureInProgress());
            assertEquals(PlayerColor.BLACK, engine.getCurrentTurn());
            // Dopiero teraz oba zbite piony znikają z planszy
            assertEquals('.', secondJump.getBoard().pieceAt(1, 1)); // B2
            assertEquals('.', secondJump.getBoard().pieceAt(3, 3)); // D4
            assertEquals('w', secondJump.getBoard().pieceAt(4, 4)); // E5
        }

        @Test
        void shouldEnforceMaximumCapturePath() {
            Board board = new Board();
            board.placePiece(0, 2, new Piece(PlayerColor.WHITE, PieceType.MAN)); // C1
            // Krótsza ścieżka (1 bicie): B2 -> lądowanie na A3
            board.placePiece(1, 1, new Piece(PlayerColor.BLACK, PieceType.MAN)); // B2
            // Dłuższa ścieżka (2 bicia): D2 -> E3 -> F4 -> G5
            board.placePiece(1, 3, new Piece(PlayerColor.BLACK, PieceType.MAN)); // D2
            board.placePiece(3, 5, new Piece(PlayerColor.BLACK, PieceType.MAN)); // F4
            CheckersEngine engine = new CheckersEngine(board, PlayerColor.WHITE);

            // Legalny powinien być wyłącznie początek dłuższej ścieżki
            assertEquals(List.of(Move.fromNotation("C1-E3")), engine.getLegalMoves());

            // Krótsze bicie C1-A3 musi zostać odrzucone (Zasada 6)
            assertFalse(engine.applyMove(PlayerColor.WHITE, Move.fromNotation("C1-A3")).isValid());

            // Dłuższa ścieżka przechodzi poprawnie
            MoveResult step1 = engine.applyMove(PlayerColor.WHITE, Move.fromNotation("C1-E3"));
            assertTrue(step1.isValid());
            assertTrue(step1.isCaptureInProgress());

            MoveResult step2 = engine.applyMove(PlayerColor.WHITE, Move.fromNotation("E3-G5"));
            assertTrue(step2.isValid());
            assertFalse(step2.isCaptureInProgress());
            assertEquals('b', step2.getBoard().pieceAt(1, 1)); // B2 nietknięty
            assertEquals('.', step2.getBoard().pieceAt(1, 3)); // D2 zbity
            assertEquals('.', step2.getBoard().pieceAt(3, 5)); // F4 zbity
        }
    }

    @Nested
    class PromotionTests {

        @Test
        void shouldPromoteWhiteAndBlackMenWhenStoppingOnLastRow() {
            Board board = new Board();
            board.placePiece(6, 0, new Piece(PlayerColor.WHITE, PieceType.MAN)); // A7
            board.placePiece(1, 7, new Piece(PlayerColor.BLACK, PieceType.MAN)); // H2
            CheckersEngine engine = new CheckersEngine(board, PlayerColor.WHITE);

            MoveResult whitePromo = engine.applyMove(PlayerColor.WHITE, Move.fromNotation("A7-B8"));
            assertTrue(whitePromo.isValid());
            assertEquals('W', whitePromo.getBoard().pieceAt(7, 1)); // B8 -> biała damka

            MoveResult blackPromo = engine.applyMove(PlayerColor.BLACK, Move.fromNotation("H2-G1"));
            assertTrue(blackPromo.isValid());
            assertEquals('B', blackPromo.getBoard().pieceAt(0, 6)); // G1 -> czarna damka
        }

        @Test
        void shouldNotPromoteWhenPassingThroughLastRowMidMultiCapture() {
            Board board = new Board();
            board.placePiece(5, 1, new Piece(PlayerColor.WHITE, PieceType.MAN)); // B6
            board.placePiece(6, 2, new Piece(PlayerColor.BLACK, PieceType.MAN)); // C7
            board.placePiece(6, 4, new Piece(PlayerColor.BLACK, PieceType.MAN)); // E7
            board.placePiece(7, 7, new Piece(PlayerColor.BLACK, PieceType.MAN)); // H8
            CheckersEngine engine = new CheckersEngine(board, PlayerColor.WHITE);

            // Pierwszy skok na linię przemiany D8, ale pion musi bić dalej na F6
            MoveResult step1 = engine.applyMove(PlayerColor.WHITE, Move.fromNotation("B6-D8"));
            assertTrue(step1.isValid());
            assertTrue(step1.isCaptureInProgress());
            assertEquals('w', step1.getBoard().pieceAt(7, 3)); // nadal zwykły pion, nie damka

            MoveResult step2 = engine.applyMove(PlayerColor.WHITE, Move.fromNotation("D8-F6"));
            assertTrue(step2.isValid());
            assertFalse(step2.isCaptureInProgress());
            assertEquals('w', step2.getBoard().pieceAt(5, 5)); // skończył na F6 -> brak promocji (Zasada 7)
        }
    }

    @Nested
    class KingTests {

        @Test
        void shouldAllowKingToFlyMultipleSquaresForwardAndBackward() {
            Board board = new Board();
            board.placePiece(0, 0, new Piece(PlayerColor.WHITE, PieceType.KING)); // A1
            board.placePiece(7, 1, new Piece(PlayerColor.BLACK, PieceType.MAN));  // B8 (inna przekątna)
            CheckersEngine engine = new CheckersEngine(board, PlayerColor.WHITE);

            MoveResult forwardFly = engine.applyMove(PlayerColor.WHITE, Move.fromNotation("A1-F6"));
            assertTrue(forwardFly.isValid());
            assertEquals('W', forwardFly.getBoard().pieceAt(5, 5));

            assertTrue(engine.applyMove(PlayerColor.BLACK, Move.fromNotation("B8-A7")).isValid());

            MoveResult backwardFly = engine.applyMove(PlayerColor.WHITE, Move.fromNotation("F6-B2"));
            assertTrue(backwardFly.isValid());
            assertEquals('W', backwardFly.getBoard().pieceAt(1, 1));
        }

        @Test
        void shouldForceKingToLandOnSquareEnablingMaximumCapture() {
            Board board = new Board();
            board.placePiece(0, 0, new Piece(PlayerColor.WHITE, PieceType.KING)); // A1
            board.placePiece(2, 2, new Piece(PlayerColor.BLACK, PieceType.MAN));  // C3
            board.placePiece(3, 5, new Piece(PlayerColor.BLACK, PieceType.MAN));  // F4 (do zbicia TYLKO z E5)
            board.placePiece(7, 7, new Piece(PlayerColor.BLACK, PieceType.MAN));  // H8
            CheckersEngine engine = new CheckersEngine(board, PlayerColor.WHITE);

            // Lądowanie na D4 lub F6 daje tylko 1 bicie -> musi zostać odrzucone
            assertFalse(engine.applyMove(PlayerColor.WHITE, Move.fromNotation("A1-D4")).isValid());
            assertFalse(engine.applyMove(PlayerColor.WHITE, Move.fromNotation("A1-F6")).isValid());

            // Jedynie E5 pozwala potem zbić F4 (2 bicia)
            MoveResult step1 = engine.applyMove(PlayerColor.WHITE, Move.fromNotation("A1-E5"));
            assertTrue(step1.isValid());
            assertTrue(step1.isCaptureInProgress());

            MoveResult step2 = engine.applyMove(PlayerColor.WHITE, Move.fromNotation("E5-H2"));
            assertTrue(step2.isValid());
            assertFalse(step2.isCaptureInProgress());
            assertEquals('.', step2.getBoard().pieceAt(2, 2)); // C3 zbity
            assertEquals('.', step2.getBoard().pieceAt(3, 5)); // F4 zbity
            assertEquals('W', step2.getBoard().pieceAt(1, 7)); // H2 damka
        }

        @Test
        void shouldNotAllowKingToJumpBackOverAlreadyCapturedPiece() {
            Board board = new Board();
            board.placePiece(0, 0, new Piece(PlayerColor.WHITE, PieceType.KING)); // A1
            board.placePiece(2, 2, new Piece(PlayerColor.BLACK, PieceType.MAN));  // C3
            board.placePiece(7, 7, new Piece(PlayerColor.BLACK, PieceType.MAN));  // H8
            CheckersEngine engine = new CheckersEngine(board, PlayerColor.WHITE);

            // Damka przeskakuje C3 i ląduje na E5 — nie może skoczyć z powrotem nad C3
            MoveResult capture = engine.applyMove(PlayerColor.WHITE, Move.fromNotation("A1-E5"));
            assertTrue(capture.isValid());
            assertFalse(capture.isCaptureInProgress());
            assertEquals('.', capture.getBoard().pieceAt(2, 2));
            assertEquals(PlayerColor.BLACK, engine.getCurrentTurn());
        }
    }
}