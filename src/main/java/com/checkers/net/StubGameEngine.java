package com.checkers.net;

import com.checkers.core.BoardSnapshot;
import com.checkers.core.GameEngine;
import com.checkers.core.Move;
import com.checkers.core.MoveResult;
import com.checkers.core.PlayerColor;

public class StubGameEngine implements GameEngine {
    
    private PlayerColor currentTurn = PlayerColor.WHITE;
    private char[][] grid = new char[8][8];

    public StubGameEngine() {
        startNewGame();
    }

    @Override
    public void startNewGame() {
        currentTurn = PlayerColor.WHITE;
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                grid[r][c] = '.';
                boolean darkSquare = ((r + c) % 2 == 1);
                if (darkSquare && r < 3) {
                    grid[r][c] = 'w';
                }else if (darkSquare && r > 4) {
                    grid[r][c] = 'b';
                }
            }
        }
    }

    @Override
    public PlayerColor getCurrentTurn() {
        return currentTurn;
    }

    @Override
    public BoardSnapshot getBoardSnapshot() {
        char[][] copy = new char[8][8];
        for (int r = 0; r < 8; r++) {
            System.arraycopy(grid[r], 0, copy[r], 0, 8);
        }
        return new StubBoardSnapshot(copy);
    }

    @Override
    public MoveResult applyMove(PlayerColor player, Move move) {
        if (player != currentTurn) {
            return MoveResult.invalid("Nie Twoja tura");
        }
        int fromR = move.getFrom().getRow();
        int fromC = move.getFrom().getCol();
        int toR = move.getTo().getRow();
        int toC = move.getTo().getCol();

        char piece = grid[fromR][fromC];
        if (piece == '.') {
            return MoveResult.invalid("Na polu startowym nie ma piona");
        }
        if (grid[toR][toC] != '.') {
            return MoveResult.invalid("Pole docelowe jest zajęte");
        }

        grid[toR][toC] = piece;
        grid[fromR][fromC] = '.';
        currentTurn = (currentTurn == PlayerColor.WHITE) ? PlayerColor.BLACK : PlayerColor.WHITE;

        return MoveResult.valid(getBoardSnapshot(), currentTurn);
    }

    private static class StubBoardSnapshot implements BoardSnapshot {
        private final char[][] board;

        private StubBoardSnapshot(char[][] board) {
            this.board = board;
        }

        @Override
        public char pieceAt(int row, int col) {
            return board[row][col];
        }

        @Override
        public String serialize() {
            StringBuilder sb = new StringBuilder(64);
            for (int r = 0; r < 8; r++) {
                for (int c = 0; c < 8; c++) {
                    sb.append(board[r][c]);
                }
            }
            return sb.toString();
        }
    }
}
