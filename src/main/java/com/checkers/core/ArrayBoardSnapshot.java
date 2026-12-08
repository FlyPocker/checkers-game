package com.checkers.core;

public class ArrayBoardSnapshot implements BoardSnapshot {
    private final char[][] grid;

    public ArrayBoardSnapshot(Board board) {
        this.grid = new char[Board.SIZE][Board.SIZE];
        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                Piece piece = board.getPieceAt(row, col);
                if (piece != null) {
                    grid[row][col] = piece.toSymbol();
                } else {
                    grid[row][col] = board.isDarkSquare(row, col) ? '.' : ' ';
                }
            }
        }
    }

    @Override
    public char pieceAt(int row, int col) {
        if (row < 0 || row >= Board.SIZE || col < 0 || col >= Board.SIZE) {
            throw new IllegalArgumentException("Pozycja poza planszą: (" + row + ", " + col + ")");
        }
        return grid[row][col];
    }

    @Override
    public String serialize() {
        StringBuilder sb = new StringBuilder();
        for (int row = Board.SIZE - 1; row >= 0; row--) {
            for (int col = 0; col < Board.SIZE; col++) {
                sb.append(grid[row][col]);
            }
            if (row > 0) {
                sb.append(';');
            }
        }
        return sb.toString();
    }
}