package com.checkers.core;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public enum PieceType {
    MAN {
        @Override
        public List<Move> findNormalMoves(Board board, Position from, PlayerColor player) {
            List<Move> moves = new ArrayList<>();
            int forwardDir = (player == PlayerColor.WHITE) ? 1 : -1;
            int targetRow = from.getRow() + forwardDir;

            for (int dCol : new int[]{-1, 1}) {
                int targetCol = from.getCol() + dCol;
                if (board.isWithinBounds(targetRow, targetCol) && board.isEmpty(targetRow, targetCol)) {
                    moves.add(new Move(from, new Position(targetRow, targetCol)));
                }
            }
            return moves;
        }

        @Override
        public Map<Move, Position> findSingleCaptures(
                Board board,
                Position from,
                PlayerColor player,
                Set<Position> alreadyCaptured) {

            Map<Move, Position> captures = new HashMap<>();

            for (int[] dir : DIAGONAL_DIRS) {
                int midRow = from.getRow() + dir[0];
                int midCol = from.getCol() + dir[1];
                int landRow = from.getRow() + 2 * dir[0];
                int landCol = from.getCol() + 2 * dir[1];

                if (!board.isWithinBounds(landRow, landCol)) {
                    continue;
                }

                Position midPos = new Position(midRow, midCol);
                Piece midPiece = board.getPieceAt(midRow, midCol);

                if (midPiece != null
                        && midPiece.getColor() != player
                        && !alreadyCaptured.contains(midPos)
                        && board.isEmpty(landRow, landCol)) {
                    Move move = new Move(from, new Position(landRow, landCol));
                    captures.put(move, midPos);
                }
            }
            return captures;
        }
    },

    KING {
        @Override
        public List<Move> findNormalMoves(Board board, Position from, PlayerColor player) {
            List<Move> moves = new ArrayList<>();

            for (int[] dir : DIAGONAL_DIRS) {
                int r = from.getRow() + dir[0];
                int c = from.getCol() + dir[1];

                // Damka leci po przekątnej dopóki pola są puste
                while (board.isWithinBounds(r, c) && board.isEmpty(r, c)) {
                    moves.add(new Move(from, new Position(r, c)));
                    r += dir[0];
                    c += dir[1];
                }
            }
            return moves;
        }

        @Override
        public Map<Move, Position> findSingleCaptures(
                Board board,
                Position from,
                PlayerColor player,
                Set<Position> alreadyCaptured) {

            Map<Move, Position> captures = new HashMap<>();

            for (int[] dir : DIAGONAL_DIRS) {
                int r = from.getRow() + dir[0];
                int c = from.getCol() + dir[1];

                // Szukamy pierwszego napotkanego piona na tej przekątnej
                while (board.isWithinBounds(r, c) && board.isEmpty(r, c)) {
                    r += dir[0];
                    c += dir[1];
                }

                if (!board.isWithinBounds(r, c)) {
                    continue; // Doszliśmy do krawędzi planszy, nikogo nie było
                }

                Position enemyPos = new Position(r, c);
                Piece foundPiece = board.getPieceAt(r, c);

                // Jeśli to nasz pion albo pion już zbity w tej turze — kierunek zablokowany
                if (foundPiece.getColor() == player || alreadyCaptured.contains(enemyPos)) {
                    continue;
                }

                // Zbieramy wszystkie wolne pola lądowania za zbijanym pionem
                int landRow = r + dir[0];
                int landCol = c + dir[1];

                while (board.isWithinBounds(landRow, landCol) && board.isEmpty(landRow, landCol)) {
                    Move move = new Move(from, new Position(landRow, landCol));
                    captures.put(move, enemyPos);
                    landRow += dir[0];
                    landCol += dir[1];
                }
            }
            return captures;
        }
    };

    private static final int[][] DIAGONAL_DIRS = {
            {-1, -1}, {-1, 1}, {1, -1}, {1, 1}
    };

    public abstract List<Move> findNormalMoves(Board board, Position from, PlayerColor player);

    public abstract Map<Move, Position> findSingleCaptures(
            Board board,
            Position from,
            PlayerColor player,
            Set<Position> alreadyCaptured);
}