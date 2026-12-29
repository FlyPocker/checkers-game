package com.checkers.core;

public class MoveResult {
    private final boolean valid;
    private final BoardSnapshot board;
    private final PlayerColor nextTurn;
    private final String reason;
    private final boolean captureInProgress;
    private final GameStatus status;

    private MoveResult(
            boolean valid,
            BoardSnapshot board,
            PlayerColor nextTurn,
            String reason,
            boolean captureInProgress,
            GameStatus status) {
        this.valid = valid;
        this.board = board;
        this.nextTurn = nextTurn;
        this.reason = reason;
        this.captureInProgress = captureInProgress;
        this.status = status;
    }

    public static MoveResult valid(BoardSnapshot board, PlayerColor nextTurn) {
        return valid(board, nextTurn, GameStatus.IN_PROGRESS);
    }

    public static MoveResult valid(BoardSnapshot board, PlayerColor nextTurn, GameStatus status) {
        return new MoveResult(true, board, nextTurn, null, false, status);
    }

    public static MoveResult ongoing(BoardSnapshot board, PlayerColor currentTurn) {
        return new MoveResult(true, board, currentTurn, null, true, GameStatus.IN_PROGRESS);
    }

    public static MoveResult invalid(String reason) {
        return new MoveResult(false, null, null, reason, false, null);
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

    public boolean isCaptureInProgress() {
        return captureInProgress;
    }

    public GameStatus getStatus() {
        return status;
    }
}