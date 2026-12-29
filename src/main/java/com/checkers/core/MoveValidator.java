package com.checkers.core;

import java.util.Set;

public class MoveValidator {
    private final AvailableMovesFinder movesFinder;

    public MoveValidator() {
        this(new AvailableMovesFinder());
    }

    public MoveValidator(AvailableMovesFinder movesFinder) {
        this.movesFinder = movesFinder;
    }

    public ValidationResult validate(
            Board board,
            PlayerColor currentTurn,
            PlayerColor player,
            Move move,
            Position activeCapturePiece,
            Set<Position> capturedInTurn) {

        if (player == null || move == null || move.getFrom() == null || move.getTo() == null) {
            return ValidationResult.rejected("Nieprawidłowe dane ruchu");
        }
        if (player != currentTurn) {
            return ValidationResult.rejected("Teraz jest tura gracza: " + currentTurn);
        }

        Position from = move.getFrom();
        Position to = move.getTo();

        if (!board.isWithinBounds(from.getRow(), from.getCol()) || !board.isWithinBounds(to.getRow(), to.getCol())) {
            return ValidationResult.rejected("Pozycja poza planszą 8x8");
        }
        if (from.equals(to)) {
            return ValidationResult.rejected("Pole docelowe musi być różne od pola startowego");
        }
        if (!board.isDarkSquare(from.getRow(), from.getCol()) || !board.isDarkSquare(to.getRow(), to.getCol())) {
            return ValidationResult.rejected("Gra toczy się wyłącznie na ciemnych polach");
        }
        if (board.isEmpty(from.getRow(), from.getCol())) {
            return ValidationResult.rejected("Na polu " + from.toNotation() + " nie ma żadnego piona");
        }
        if (!board.hasPieceOfColor(from.getRow(), from.getCol(), player)) {
            return ValidationResult.rejected("Nie możesz poruszać pionem przeciwnika");
        }
        if (!board.isEmpty(to.getRow(), to.getCol())) {
            return ValidationResult.rejected("Pole docelowe " + to.toNotation() + " jest już zajęte");
        }

        // Jeśli trwa bicie wielokrotne, gracz może ruszać tylko tym samym pionem
        if (activeCapturePiece != null && !from.equals(activeCapturePiece)) {
            return ValidationResult.rejected(
                    "Musisz kontynuować bicie pionem z pola " + activeCapturePiece.toNotation());
        }

        AvailableMovesFinder.AvailableMoves available = (activeCapturePiece != null)
                ? movesFinder.findContinuation(board, player, activeCapturePiece, capturedInTurn)
                : movesFinder.findForPlayer(board, player);

        if (available.hasCaptures()) {
            Position capturedPos = available.getCapturedPosition(move);
            if (capturedPos != null) {
                return ValidationResult.acceptedCapture(capturedPos);
            }
            return ValidationResult.rejected(
                    "Obowiązuje bicie maksymalne (wymagana liczba bić: " + available.getMaxCaptureCount() + ")");
        }

        if (available.getNormalMoves().contains(move)) {
            return ValidationResult.acceptedMove();
        }

        return ValidationResult.rejected("Nielegalny ruch dla piona");
    }

    public static class ValidationResult {
        private final boolean valid;
        private final Position capturedPosition;
        private final String errorMessage;

        private ValidationResult(boolean valid, Position capturedPosition, String errorMessage) {
            this.valid = valid;
            this.capturedPosition = capturedPosition;
            this.errorMessage = errorMessage;
        }

        public static ValidationResult acceptedMove() {
            return new ValidationResult(true, null, null);
        }

        public static ValidationResult acceptedCapture(Position capturedPosition) {
            return new ValidationResult(true, capturedPosition, null);
        }

        public static ValidationResult rejected(String errorMessage) {
            return new ValidationResult(false, null, errorMessage);
        }

        public boolean isValid() {
            return valid;
        }

        public Position getCapturedPosition() {
            return capturedPosition;
        }

        public String getErrorMessage() {
            return errorMessage;
        }
    }
}