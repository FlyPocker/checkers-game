package com.checkers.core;

public class Position {
    private final int row;
    private final int col;

    public Position(int row, int col) {
        this.row = row;
        this.col = col;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public static Position fromNotation(String notation) {
        if (notation == null) {
            throw new IllegalArgumentException("Pusta notacja pola");
        }
        String clean = notation.trim().toUpperCase();
        if (clean.length() != 2) {
            throw new IllegalArgumentException("Niepoprawny format pola: " + notation);
        }
        char colChar = clean.charAt(0);
        char rowChar = clean.charAt(1);
        if (colChar < 'A' || colChar > 'H' || rowChar < '1' || rowChar > '8') {
            throw new IllegalArgumentException("Pole poza planszą 8x8: " + notation);
        }
        int col = colChar - 'A';
        int row = rowChar - '1';
        return new Position(row, col);
    }

    public String toNotation() {
        char colChar = (char) ('A' + col);
        char rowChar = (char) ('1' + row);
        return "" + colChar + rowChar;
    }
}