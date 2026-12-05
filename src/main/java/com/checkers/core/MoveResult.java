package com.checkers.core;

public class MoveResult {
    private final boolean valid;
    private final BoardSnapshot board;
    private final PlayerColor nextTurn;
    private final String reason;

    private MoveResult(boolean valid, BoardSnapshot board, PlayerColor nextTurn, String reason) {
        this.valid = valid;
        this.board = board;
        this.nextTurn = nextTurn;
        this.reason = reason;
    }

    public static MoveResult valid(BoardSnapshot board, PlayerColor nextTurn) {
        return new MoveResult(true, board, nextTurn, null);
    }

    public static MoveResult invalid(String reason) {
        return new MoveResult(false, null, null, reason);
    }

    public boolean isValid() {
        return valid;
    }

    public BoardSnapshot getBoard() {
        return board;
    }

    public PlayerColor getNextTurn() {
        return nextTurn;
    }

    public String getReason() {
        return reason;
    }
}