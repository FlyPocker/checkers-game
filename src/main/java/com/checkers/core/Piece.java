package com.checkers.core;

public class Piece {
    private final PlayerColor color;
    private PieceType type;

    public Piece(PlayerColor color, PieceType type) {
        this.color = color;
        this.type = type;
    }

    public PlayerColor getColor() {
        return color;
    }

    public PieceType getType() {
        return type;
    }

    public void setType(PieceType type) {
        this.type = type;
    }

    public char toSymbol() {
        if (type == PieceType.MAN) {
            return color == PlayerColor.WHITE ? 'w' : 'b';
        }
        return color == PlayerColor.WHITE ? 'W' : 'B';
    }
}