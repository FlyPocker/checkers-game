package com.checkers.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class SmartBotStrategy implements BotStrategy {
    private final Random random;

    public SmartBotStrategy() {
        this(new Random());
    }

    public SmartBotStrategy(Random random) {
        this.random = random;
    }

    private boolean leadsToPromotion(BoardSnapshot board, Move move, PlayerColor player) {
        char ownMan = (player == PlayerColor.WHITE) ? 'w' : 'b';
        int promotionRow = (player == PlayerColor.WHITE) ? Board.SIZE - 1 : 0;

        char pieceSymbol = board.pieceAt(move.getFrom().getRow(), move.getFrom().getCol());
        return pieceSymbol == ownMan && move.getTo().getRow() == promotionRow;
    }

    private boolean capturesEnemyKing(BoardSnapshot board, Move move, PlayerColor player) {
        char enemyKing = (player == PlayerColor.WHITE) ? 'B' : 'W';

        int rowStep = Integer.compare(move.getTo().getRow(), move.getFrom().getRow());
        int colStep = Integer.compare(move.getTo().getCol(), move.getFrom().getCol());

        int r = move.getFrom().getRow() + rowStep;
        int c = move.getFrom().getCol() + colStep;

        // Idziemy po przekątnej między polem startowym a docelowym i sprawdzamy, czy przeskakujemy damkę
        while (r != move.getTo().getRow() && c != move.getTo().getCol()) {
            if (board.pieceAt(r, c) == enemyKing) {
                return true;
            }
            r += rowStep;
            c += colStep;
        }
        return false;
    }

    private int evaluateMove(BoardSnapshot board, Move move, PlayerColor player) {
        int score = 0;
        if (leadsToPromotion(board, move, player)) {
            score += 2;
        }
        if (capturesEnemyKing(board, move, player)) {
            score += 2;
        }
        return score;
    }

    @Override
    public Move chooseMove(GameEngine engine) {
        if (engine == null || engine.getGameStatus() != GameStatus.IN_PROGRESS) {
            return null;
        }
        List<Move> legalMoves = engine.getLegalMoves();
        if (legalMoves.isEmpty()) {
            return null;
        }

        BoardSnapshot board = engine.getBoardSnapshot();
        PlayerColor currentPlayer = engine.getCurrentTurn();

        int bestScore = -1;
        List<Move> bestMoves = new ArrayList<>();

        for (Move move : legalMoves) {
            int score = evaluateMove(board, move, currentPlayer);
            if (score > bestScore) {
                bestScore = score;
                bestMoves.clear();
                bestMoves.add(move);
            } else if (score == bestScore) {
                bestMoves.add(move);
            }
        }

        return bestMoves.get(random.nextInt(bestMoves.size()));
    }
}