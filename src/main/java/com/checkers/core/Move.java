package com.checkers.core;

import java.util.Objects;

public class Move {
    private final Position from;
    private final Position to;

    public Move(Position from, Position to) {
        this.from = from;
        this.to = to;
    }

    public Position getFrom() {
        return from;
    }

    public Position getTo() {
        return to;
    }

    public static Move fromNotation(String moveText) {
        if (moveText == null) {
            throw new IllegalArgumentException("Brak ruchu");
        }
        String[] parts = moveText.trim().toUpperCase().split("-");
        if (parts.length != 2) {
            throw new IllegalArgumentException("Oczekiwano formatu A3-B4, otrzymano: " + moveText);
        }
        return new Move(Position.fromNotation(parts[0]), Position.fromNotation(parts[1]));
    }

    public String toNotation() {
        return from.toNotation() + "-" + to.toNotation();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Move move)) return false;
        return Objects.equals(from, move.from) && Objects.equals(to, move.to);
    }

    @Override
    public int hashCode() {
        return Objects.hash(from, to);
    }

    @Override
    public String toString() {
        return toNotation();
    }
}