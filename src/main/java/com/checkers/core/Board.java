package com.checkers.core;

import java.util.ArrayList;
import java.util.List;

public class Board {
    public static final int SIZE = 8;
    private final Field[][] fields;

    public Board() {
        this.fields = new Field[SIZE][SIZE];
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                boolean isDark = (row + col) % 2 == 0;
                fields[row][col] = new Field(row, col, isDark);
            }
        }
    }

    // Ustawienie początkowe
    public void setupInitialPieces() {
        clear();
        // Ustawienie białych pionów
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < SIZE; col++) {
                if (isDarkSquare(row, col)) {
                    placePiece(row, col, new Piece(PlayerColor.WHITE, PieceType.MAN));
                }
            }
        }
        // Ustawienie czarnych pionów
        for (int row = 5; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                if (isDarkSquare(row, col)) {
                    placePiece(row, col, new Piece(PlayerColor.BLACK, PieceType.MAN));
                }
            }
        }
    }

    public void clear() {
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                fields[row][col].setPiece(null);
            }
        }
    }

    public boolean isWithinBounds(int row, int col) {
        return row >= 0 && row < SIZE && col >= 0 && col < SIZE;
    }

    public boolean isDarkSquare(int row, int col) {
        return isWithinBounds(row, col) && fields[row][col].isDark();
    }

    public Piece getPieceAt(int row, int col) {
        if (!isWithinBounds(row, col)) {
            return null;
        }
        return fields[row][col].getPiece();
    }

    public void placePiece(int row, int col, Piece piece) {
        if (!isWithinBounds(row, col)) {
            throw new IllegalArgumentException("Pozycja poza planszą: (" + row + ", " + col + ")");
        }
        fields[row][col].setPiece(piece);
    }

    public void removePiece(int row, int col) {
        if (isWithinBounds(row, col)) {
            fields[row][col].setPiece(null);
        }
    }

    public void movePiece(Position from, Position to) {
        Piece piece = getPieceAt(from.getRow(), from.getCol());
        removePiece(from.getRow(), from.getCol());
        placePiece(to.getRow(), to.getCol(), piece);
    }

    public boolean isEmpty(int row, int col) {
        return isWithinBounds(row, col) && fields[row][col].isEmpty();
    }

    public boolean hasPieceOfColor(int row, int col, PlayerColor color) {
        Piece piece = getPieceAt(row, col);
        return piece != null && piece.getColor() == color;
    }

    public List<Position> getPiecesPositions(PlayerColor color) {
        List<Position> positions = new ArrayList<>();
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                if (hasPieceOfColor(row, col, color)) {
                    positions.add(new Position(row, col));
                }
            }
        }
        return positions;
    }
}