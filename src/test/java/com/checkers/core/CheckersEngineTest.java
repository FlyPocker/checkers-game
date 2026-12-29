package com.checkers.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class CheckersEngineTest {

    private CheckersEngine engine;

    @BeforeEach
    void setUp() {
        engine = new CheckersEngine();
    }

    @Nested
    class TurnsAndGameStateTests {

        @Test
        void shouldStartWithWhiteTurnAndAlternateAfterValidMove() {
            assertEquals(PlayerColor.WHITE, engine.getCurrentTurn());

            MoveResult firstMove = engine.applyMove(PlayerColor.WHITE, Move.fromNotation("A3-B4"));
            assertTrue(firstMove.isValid());
            assertEquals(PlayerColor.BLACK, firstMove.getNextTurn());
            assertEquals(PlayerColor.BLACK, engine.getCurrentTurn());
        }

        @Test
        void shouldRejectMoveOutOfTurnWithoutChangingBoard() {
            MoveResult result = engine.applyMove(PlayerColor.BLACK, Move.fromNotation("B6-A5"));

            assertFalse(result.isValid());
            assertNotNull(result.getReason());
            assertEquals(PlayerColor.WHITE, engine.getCurrentTurn());
            assertEquals('b', engine.getBoardSnapshot().pieceAt(5, 1)); // B6 bez zmian
        }
    }

    @Nested
    class NormalMoveTests {

        @Test
        void shouldAllowDiagonalForwardMovesForBothColors() {
            assertTrue(engine.applyMove(PlayerColor.WHITE, Move.fromNotation("C3-D4")).isValid());
            assertTrue(engine.applyMove(PlayerColor.BLACK, Move.fromNotation("D6-C5")).isValid());
        }

        @Test
        void shouldRejectBackwardMoveWithoutCapture() {
            engine.applyMove(PlayerColor.WHITE, Move.fromNotation("A3-B4"));
            engine.applyMove(PlayerColor.BLACK, Move.fromNotation("B6-A5"));

            MoveResult backward = engine.applyMove(PlayerColor.WHITE, Move.fromNotation("B4-A3"));
            assertFalse(backward.isValid());
            assertEquals('w', engine.getBoardSnapshot().pieceAt(3, 1)); // B4 bez zmian
        }

        @Test
        void shouldRejectMovesToOccupiedOrLightSquaresAndOpponentPieces() {
            // Ruch na pole zajęte przez własnego piona
            assertFalse(engine.applyMove(PlayerColor.WHITE, Move.fromNotation("A1-B2")).isValid());
            // Ruch na jasne pole (pionowo do przodu)
            assertFalse(engine.applyMove(PlayerColor.WHITE, Move.fromNotation("A3-A4")).isValid());
            // Próba ruszenia pionem przeciwnika
            assertFalse(engine.applyMove(PlayerColor.WHITE, Move.fromNotation("B6-A5")).isValid());
        }
    }

    @Nested
    class SingleCaptureTests {

@Test
        void shouldAllowSingleCaptureForwardAndBackward() {
            Board customBoard = new Board();
            customBoard.placePiece(2, 4, new Piece(PlayerColor.WHITE, PieceType.MAN)); // E3
            customBoard.placePiece(3, 5, new Piece(PlayerColor.BLACK, PieceType.MAN)); // F4
            customBoard.placePiece(3, 7, new Piece(PlayerColor.BLACK, PieceType.MAN)); // H4 (przy krawędzi — brak dalszego bicia dla białych)
            CheckersEngine customEngine = new CheckersEngine(customBoard, PlayerColor.WHITE);

            // Bicie do przodu: E3-G5 zbija F4 (pojedyncze bicie, bo H4 stoi na krawędzi)
            MoveResult forwardCapture = customEngine.applyMove(PlayerColor.WHITE, Move.fromNotation("E3-G5"));
            assertTrue(forwardCapture.isValid());
            assertFalse(forwardCapture.isCaptureInProgress());
            assertEquals('.', forwardCapture.getBoard().pieceAt(2, 4)); // E3 puste
            assertEquals('.', forwardCapture.getBoard().pieceAt(3, 5)); // F4 zbity
            assertEquals('w', forwardCapture.getBoard().pieceAt(4, 6)); // G5 biały

            // Bicie do tyłu dla czarnych: H4-F6 zbija G5
            MoveResult backwardCapture = customEngine.applyMove(PlayerColor.BLACK, Move.fromNotation("H4-F6"));
            assertTrue(backwardCapture.isValid());
            assertEquals('.', backwardCapture.getBoard().pieceAt(3, 7)); // H4 puste
            assertEquals('.', backwardCapture.getBoard().pieceAt(4, 6)); // G5 zbity
            assertEquals('b', backwardCapture.getBoard().pieceAt(5, 5)); // F6 czarny
        }

        @Test
        void shouldEnforceMandatoryCapture() {
            Board customBoard = new Board();
            customBoard.placePiece(2, 2, new Piece(PlayerColor.WHITE, PieceType.MAN)); // C3 (ma bicie D4->E5)
            customBoard.placePiece(3, 3, new Piece(PlayerColor.BLACK, PieceType.MAN)); // D4
            CheckersEngine customEngine = new CheckersEngine(customBoard, PlayerColor.WHITE);

            // Zwykły ruch C3-B4 musi zostać odrzucony przy dostępnym biciu (Zasada 6)
            MoveResult normalMove = customEngine.applyMove(PlayerColor.WHITE, Move.fromNotation("C3-B4"));
            assertFalse(normalMove.isValid());
            assertEquals('w', customEngine.getBoardSnapshot().pieceAt(2, 2)); // C3 bez zmian
            assertEquals('b', customEngine.getBoardSnapshot().pieceAt(3, 3)); // D4 bez zmian
            assertEquals(PlayerColor.WHITE, customEngine.getCurrentTurn());
        }

        @Test
        void shouldRejectInvalidCaptures() {
            Board customBoard = new Board();
            customBoard.placePiece(2, 2, new Piece(PlayerColor.WHITE, PieceType.MAN)); // C3
            customBoard.placePiece(3, 3, new Piece(PlayerColor.WHITE, PieceType.MAN)); // D4 (własny)
            customBoard.placePiece(3, 1, new Piece(PlayerColor.BLACK, PieceType.MAN)); // B4 (przeciwnik)
            customBoard.placePiece(4, 0, new Piece(PlayerColor.BLACK, PieceType.MAN)); // A5 (blokuje lądowanie)
            CheckersEngine customEngine = new CheckersEngine(customBoard, PlayerColor.WHITE);

            // Skok nad własnym pionem
            assertFalse(customEngine.applyMove(PlayerColor.WHITE, Move.fromNotation("C3-E5")).isValid());
            // Skok nad pionem przeciwnika, gdy pole za nim (A5) jest zajęte
            assertFalse(customEngine.applyMove(PlayerColor.WHITE, Move.fromNotation("C3-A5")).isValid());
            // Skok o 2 pola nad pustym polem
            assertFalse(customEngine.applyMove(PlayerColor.WHITE, Move.fromNotation("C3-E1")).isValid());
        }
    }
}