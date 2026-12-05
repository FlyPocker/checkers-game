package com.checkers.core;

public interface GameEngine {
    void startNewGame();
    PlayerColor getCurrentTurn();
    BoardSnapshot getBoardSnapshot();
    MoveResult applyMove(PlayerColor player, Move move);
}