package com.checkers.core;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class AvailableMovesFinder {

    // Rekurencja: ile jeszcze kolejnych bić da się zrobić z aktualnej pozycji
    private int countMaxCapturesFrom(
            Board board,
            Position currentPos,
            PlayerColor player,
            Set<Position> alreadyCaptured) {

        Piece piece = board.getPieceAt(currentPos.getRow(), currentPos.getCol());
        Map<Move, Position> nextCaptures = piece.getType()
                .findSingleCaptures(board, currentPos, player, alreadyCaptured);

        int bestNext = 0;
        for (Move jump : nextCaptures.keySet()) {
            Position capturedPos = nextCaptures.get(jump);

            board.movePiece(jump.getFrom(), jump.getTo());
            alreadyCaptured.add(capturedPos);

            int totalFromHere = 1 + countMaxCapturesFrom(board, jump.getTo(), player, alreadyCaptured);
            if (totalFromHere > bestNext) {
                bestNext = totalFromHere;
            }

            alreadyCaptured.remove(capturedPos);
            board.movePiece(jump.getTo(), jump.getFrom());
        }
        return bestNext;
    }

    // Wybiera z podanej mapy bić wyłącznie te, które prowadzą do największej liczby zbić
    private AvailableMoves pickBestCaptures(
            Board board,
            Map<Move, Position> candidateCaptures,
            PlayerColor player,
            Set<Position> alreadyCapturedInTurn) {

        int maxCaptures = 0;
        Map<Move, Position> bestCaptures = new HashMap<>();

        for (Move jump : candidateCaptures.keySet()) {
            Position capturedPos = candidateCaptures.get(jump);

            Set<Position> visitedCaptured = new HashSet<>(alreadyCapturedInTurn);
            visitedCaptured.add(capturedPos);

            board.movePiece(jump.getFrom(), jump.getTo());
            int totalCaptures = 1 + countMaxCapturesFrom(board, jump.getTo(), player, visitedCaptured);
            board.movePiece(jump.getTo(), jump.getFrom());

            if (totalCaptures > maxCaptures) {
                maxCaptures = totalCaptures;
                bestCaptures.clear();
                bestCaptures.put(jump, capturedPos);
            } else if (totalCaptures == maxCaptures) {
                bestCaptures.put(jump, capturedPos);
            }
        }

        return new AvailableMoves(bestCaptures, new ArrayList<>(), maxCaptures);
    }

    // Dalsze skoki w trakcie bicia wielokrotnego (dla jednego aktywnego piona lub damki)
    public AvailableMoves findContinuation(
            Board board,
            PlayerColor player,
            Position activePos,
            Set<Position> capturedInTurn) {

        Piece piece = board.getPieceAt(activePos.getRow(), activePos.getCol());
        if (piece == null) {
            return new AvailableMoves(new HashMap<>(), new ArrayList<>(), 0);
        }

        Map<Move, Position> nextCaptures = piece.getType()
                .findSingleCaptures(board, activePos, player, capturedInTurn);

        if (nextCaptures.isEmpty()) {
            return new AvailableMoves(new HashMap<>(), new ArrayList<>(), 0);
        }
        return pickBestCaptures(board, nextCaptures, player, capturedInTurn);
    }

    // Główna metoda: zbiera zwykłe ruchy i bicia dla wszystkich figur gracza
    public AvailableMoves findForPlayer(Board board, PlayerColor player) {
        List<Move> normalMoves = new ArrayList<>();
        Map<Move, Position> allCaptures = new HashMap<>();
        Set<Position> noCapturedYet = new HashSet<>();

        for (Position from : board.getPiecesPositions(player)) {
            Piece piece = board.getPieceAt(from.getRow(), from.getCol());
            normalMoves.addAll(piece.getType().findNormalMoves(board, from, player));
            allCaptures.putAll(piece.getType().findSingleCaptures(board, from, player, noCapturedYet));
        }

        if (!allCaptures.isEmpty()) {
            return pickBestCaptures(board, allCaptures, player, noCapturedYet);
        }
        return new AvailableMoves(new HashMap<>(), normalMoves, 0);
    }

    // Prosty pojemnik na wynik wyszukiwania
    public static class AvailableMoves {
        private final Map<Move, Position> bestCaptures;
        private final List<Move> normalMoves;
        private final int maxCaptureCount;

        public AvailableMoves(Map<Move, Position> bestCaptures, List<Move> normalMoves, int maxCaptureCount) {
            this.bestCaptures = bestCaptures;
            this.normalMoves = normalMoves;
            this.maxCaptureCount = maxCaptureCount;
        }

        public boolean hasCaptures() {
            return !bestCaptures.isEmpty();
        }

        public int getMaxCaptureCount() {
            return maxCaptureCount;
        }

        public Position getCapturedPosition(Move move) {
            return bestCaptures.get(move);
        }

        public List<Move> getNormalMoves() {
            return normalMoves;
        }

        public List<Move> getLegalMoves() {
            if (hasCaptures()) {
                return new ArrayList<>(bestCaptures.keySet());
            }
            return normalMoves;
        }
    }
}