package com.checkers.core;

public class CheckersEngine implements GameEngine {
    private final Board board;
    private final MoveValidator moveValidator;
    private PlayerColor currentTurn;

    public CheckersEngine() {
        this(new Board(), PlayerColor.WHITE);
        startNewGame();
    }

    public CheckersEngine(Board customBoard, PlayerColor startingTurn) {
        this.board = customBoard;
        this.moveValidator = new MoveValidator();
        this.currentTurn = startingTurn;
    }

    @Override
    public void startNewGame() {
        board.setupInitialPieces();
        currentTurn = PlayerColor.WHITE;
    }

    @Override
    public PlayerColor getCurrentTurn() {
        return currentTurn;
    }

    @Override
    public BoardSnapshot getBoardSnapshot() {
        return new ArrayBoardSnapshot(board);
    }

    @Override
    public MoveResult applyMove(PlayerColor player, Move move) {
        PieceType.MoveValidationResult validation = moveValidator.validate(board, currentTurn, player, move);
        if (!validation.isValid()) {
            return MoveResult.invalid(validation.getErrorMessage());
        }

        board.movePiece(move.getFrom(), move.getTo());
        if (validation.getCapturedPosition() != null) {
            Position captured = validation.getCapturedPosition();
            board.removePiece(captured.getRow(), captured.getCol());
        }

        currentTurn = (currentTurn == PlayerColor.WHITE) ? PlayerColor.BLACK : PlayerColor.WHITE;
        return MoveResult.valid(getBoardSnapshot(), currentTurn);
    }
}