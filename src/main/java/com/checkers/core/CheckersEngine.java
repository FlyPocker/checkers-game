package com.checkers.core;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class CheckersEngine implements GameEngine {
    public static final int MAX_KING_ONLY_HALF_MOVES = 30; // 15 ruchów damek każdego z graczy

    private final Board board;
    private final AvailableMovesFinder movesFinder;
    private final MoveValidator moveValidator;
    private PlayerColor currentTurn;
    private GameStatus status;
    private Position activeCapturePiece;
    private final Set<Position> capturedInTurn;
    private int kingMovesWithoutCapture;
    private final Map<String, Integer> positionCounts;

    public CheckersEngine() {
        this(new Board(), PlayerColor.WHITE);
        startNewGame();
    }

    public CheckersEngine(Board customBoard, PlayerColor startingTurn) {
        this.board = customBoard;
        this.movesFinder = new AvailableMovesFinder();
        this.moveValidator = new MoveValidator(movesFinder);
        this.currentTurn = startingTurn;
        this.status = GameStatus.IN_PROGRESS;
        this.activeCapturePiece = null;
        this.capturedInTurn = new HashSet<>();
        this.kingMovesWithoutCapture = 0;
        this.positionCounts = new HashMap<>();
        recordCurrentPosition();
    }

    @Override
    public void startNewGame() {
        board.setupInitialPieces();
        currentTurn = PlayerColor.WHITE;
        status = GameStatus.IN_PROGRESS;
        activeCapturePiece = null;
        capturedInTurn.clear();
        kingMovesWithoutCapture = 0;
        positionCounts.clear();
        recordCurrentPosition();
    }

    @Override
    public PlayerColor getCurrentTurn() {
        return currentTurn;
    }

    @Override
    public GameStatus getGameStatus() {
        return status;
    }

    @Override
    public BoardSnapshot getBoardSnapshot() {
        return new ArrayBoardSnapshot(board);
    }

    @Override
    public List<Move> getLegalMoves() {
        if (status != GameStatus.IN_PROGRESS) {
            return new ArrayList<>();
        }
        if (activeCapturePiece != null) {
            return movesFinder
                    .findContinuation(board, currentTurn, activeCapturePiece, capturedInTurn)
                    .getLegalMoves();
        }
        return movesFinder.findForPlayer(board, currentTurn).getLegalMoves();
    }

    @Override
    public MoveResult applyMove(PlayerColor player, Move move) {
        if (status != GameStatus.IN_PROGRESS) {
            return MoveResult.invalid("Gra została już zakończona: " + status);
        }

        MoveValidator.ValidationResult validation = moveValidator.validate(
                board, currentTurn, player, move, activeCapturePiece, capturedInTurn);

        if (!validation.isValid()) {
            return MoveResult.invalid(validation.getErrorMessage());
        }

        // Zapamiętujemy przed promocją, czy ten ruch wykonała damka
        Piece movingPiece = board.getPieceAt(move.getFrom().getRow(), move.getFrom().getCol());
        boolean movedAsKing = (movingPiece.getType() == PieceType.KING);
        boolean wasCapture = (validation.getCapturedPosition() != null);

        board.movePiece(move.getFrom(), move.getTo());

        if (wasCapture) {
            // Zasada 5: zapamiętujemy zbitego piona, ale jeszcze go NIE zdejmujemy z planszy
            capturedInTurn.add(validation.getCapturedPosition());

            AvailableMovesFinder.AvailableMoves continuation = movesFinder.findContinuation(
                    board, player, move.getTo(), capturedInTurn);

            if (continuation.hasCaptures()) {
                activeCapturePiece = move.getTo();
                return MoveResult.ongoing(getBoardSnapshot(), currentTurn);
            }

            // Koniec sekwencji bicia: dopiero teraz zdejmujemy wszystkie zbite piony
            for (Position capturedPos : capturedInTurn) {
                board.removePiece(capturedPos.getRow(), capturedPos.getCol());
            }
            capturedInTurn.clear();
            activeCapturePiece = null;
        }

        // Zasada 7: promocja na damkę następuje TYLKO po zakończeniu całego ruchu
        promoteIfEligible(move.getTo(), player);

        // Aktualizacja liczników pod remis (Zasada 9)
        if (!wasCapture && movedAsKing) {
            kingMovesWithoutCapture++;
        } else {
            kingMovesWithoutCapture = 0;
            positionCounts.clear(); // Po biciu lub ruchu zwykłym pionem poprzednie układy nie wrócą
        }

        // Zmiana tury i sprawdzenie końca gry
        currentTurn = (currentTurn == PlayerColor.WHITE) ? PlayerColor.BLACK : PlayerColor.WHITE;
        updateGameStatusAfterTurn();

        return MoveResult.valid(getBoardSnapshot(), currentTurn, status);
    }

    @Override
    public MoveResult resign(PlayerColor player) {
        if (player == null) {
            return MoveResult.invalid("Nie wskazano gracza");
        }
        if (status != GameStatus.IN_PROGRESS) {
            return MoveResult.invalid("Gra została już zakończona: " + status);
        }

        capturedInTurn.clear();
        activeCapturePiece = null;
        status = (player == PlayerColor.WHITE) ? GameStatus.BLACK_WON : GameStatus.WHITE_WON;
        return MoveResult.valid(getBoardSnapshot(), currentTurn, status);
    }

    private void promoteIfEligible(Position landingPos, PlayerColor player) {
        Piece piece = board.getPieceAt(landingPos.getRow(), landingPos.getCol());
        if (piece == null || piece.getType() != PieceType.MAN) {
            return;
        }
        int lastRow = (player == PlayerColor.WHITE) ? Board.SIZE - 1 : 0;
        if (landingPos.getRow() == lastRow) {
            piece.setType(PieceType.KING);
        }
    }

    private void updateGameStatusAfterTurn() {
        // Brak pionów LUB wszystkie piony zablokowane -> brak legalnych ruchów
        if (movesFinder.findForPlayer(board, currentTurn).getLegalMoves().isEmpty()) {
            status = (currentTurn == PlayerColor.WHITE) ? GameStatus.BLACK_WON : GameStatus.WHITE_WON;
            return;
        }

        int occurrences = recordCurrentPosition();
        if (kingMovesWithoutCapture >= MAX_KING_ONLY_HALF_MOVES || occurrences >= 3) {
            status = GameStatus.DRAW;
        }
    }

    private int recordCurrentPosition() {
        String key = currentTurn + "|" + getBoardSnapshot().serialize();
        int count = positionCounts.getOrDefault(key, 0) + 1;
        positionCounts.put(key, count);
        return count;
    }
}