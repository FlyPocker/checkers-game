package com.checkers.core;

public interface BoardSnapshot {
    char pieceAt(int row, int col);
    String serialize();
}