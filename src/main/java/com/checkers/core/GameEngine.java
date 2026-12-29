package com.checkers.core;

import java.util.List;

public interface GameEngine {
    void startNewGame();
    PlayerColor getCurrentTurn();
    BoardSnapshot getBoardSnapshot();
    MoveResult applyMove(PlayerColor player, Move move);
    List<Move> getLegalMoves();

    GameStatus getGameStatus();
    MoveResult resign(PlayerColor player);
}