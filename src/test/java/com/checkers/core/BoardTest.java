package com.checkers.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BoardTest {

    private Board board;

    @BeforeEach
    void setUp() {
        board = new Board();
    }

    @Test
    void shouldCorrectlyIdentifyDarkAndLightSquares() {
        assertTrue(board.isDarkSquare(0, 0));  // A1 - ciemne
        assertFalse(board.isDarkSquare(0, 1)); // B1 - jasne
        assertTrue(board.isDarkSquare(7, 7));  // H8 - ciemne
        assertFalse(board.isDarkSquare(-1, 0)); // poza planszą
        assertFalse(board.isDarkSquare(8, 8));  // poza planszą
    }

    @Test
    void shouldPlace12WhiteAnd12BlackPiecesOnInitialSetup() {
        board.setupInitialPieces();

        int whiteCount = 0;
        int blackCount = 0;

        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                if (board.hasPieceOfColor(row, col, PlayerColor.WHITE)) {
                    assertTrue(board.isDarkSquare(row, col));
                    assertTrue(row <= 2);
                    whiteCount++;
                } else if (board.hasPieceOfColor(row, col, PlayerColor.BLACK)) {
                    assertTrue(board.isDarkSquare(row, col));
                    assertTrue(row >= 5);
                    blackCount++;
                }
            }
        }

        assertEquals(12, whiteCount);
        assertEquals(12, blackCount);
        assertTrue(board.isEmpty(3, 1)); // B4 - środek planszy pusty
        assertTrue(board.isEmpty(4, 2)); // C5 - środek planszy pusty
    }

    @Test
    void shouldMoveAndRemovePiecesProperly() {
        Piece whitePiece = new Piece(PlayerColor.WHITE, PieceType.MAN);
        board.placePiece(2, 0, whitePiece); // A3

        board.movePiece(new Position(2, 0), new Position(3, 1)); // A3 -> B4
        assertTrue(board.isEmpty(2, 0));
        assertTrue(board.hasPieceOfColor(3, 1, PlayerColor.WHITE));

        board.removePiece(3, 1);
        assertTrue(board.isEmpty(3, 1));
    }

    @Test
    void shouldCreateAccurateSnapshotAndSerializeTopToBottom() {
        board.setupInitialPieces();
        BoardSnapshot snapshot = new ArrayBoardSnapshot(board);

        assertEquals('w', snapshot.pieceAt(0, 0)); // A1
        assertEquals(' ', snapshot.pieceAt(0, 1)); // B1 (jasne)
        assertEquals('.', snapshot.pieceAt(3, 1)); // B4 (puste ciemne)
        assertEquals('b', snapshot.pieceAt(7, 7)); // H8

        String[] rows = snapshot.serialize().split(";");
        assertEquals(8, rows.length);
        assertEquals(" b b b b", rows[0]); // Wiersz 8 (na samej górze)
        assertEquals("w w w w ", rows[7]); // Wiersz 1 (na samym dole)
    }
}