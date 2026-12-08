package com.checkers.core;

public class MoveValidator {

    public PieceType.MoveValidationResult validate(Board board, PlayerColor currentTurn, PlayerColor player, Move move) {
        if (player == null || move == null || move.getFrom() == null || move.getTo() == null) {
            return PieceType.MoveValidationResult.rejected("Nieprawidłowe dane ruchu");
        }
        if (player != currentTurn) {
            return PieceType.MoveValidationResult.rejected("Teraz jest tura gracza: " + currentTurn);
        }

        Position from = move.getFrom();
        Position to = move.getTo();

        if (!board.isWithinBounds(from.getRow(), from.getCol()) || !board.isWithinBounds(to.getRow(), to.getCol())) {
            return PieceType.MoveValidationResult.rejected("Pozycja poza planszą 8x8");
        }
        if (from.getRow() == to.getRow() && from.getCol() == to.getCol()) {
            return PieceType.MoveValidationResult.rejected("Pole docelowe musi być różne od pola startowego");
        }
        if (!board.isDarkSquare(from.getRow(), from.getCol()) || !board.isDarkSquare(to.getRow(), to.getCol())) {
            return PieceType.MoveValidationResult.rejected("Gra toczy się wyłącznie na ciemnych polach");
        }
        if (board.isEmpty(from.getRow(), from.getCol())) {
            return PieceType.MoveValidationResult.rejected("Na polu " + from.toNotation() + " nie ma żadnego piona");
        }
        if (!board.hasPieceOfColor(from.getRow(), from.getCol(), player)) {
            return PieceType.MoveValidationResult.rejected("Nie możesz poruszać pionem przeciwnika");
        }
        if (!board.isEmpty(to.getRow(), to.getCol())) {
            return PieceType.MoveValidationResult.rejected("Pole docelowe " + to.toNotation() + " jest już zajęte");
        }

        Piece piece = board.getPieceAt(from.getRow(), from.getCol());
        return piece.getType().validate(board, player, from, to);
    }
}