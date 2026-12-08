package com.checkers.core;

public class Field {
    private final int row;
    private final int col;
    private final boolean dark;
    private Piece piece;

    public Field(int row, int col, boolean dark) {
        this.row = row;
        this.col = col;
        this.dark = dark;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public boolean isDark() {
        return dark;
    }

    public boolean isEmpty() {
        return piece == null;
    }

    public Piece getPiece() {
        return piece;
    }

    public void setPiece(Piece piece) {
        this.piece = piece;
    }
}