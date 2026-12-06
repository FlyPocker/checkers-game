package com.checkers.net;

import com.checkers.core.GameEngine;
import com.checkers.core.Move;
import com.checkers.core.MoveResult;
import com.checkers.core.PlayerColor;

public class GameSession {
    private final GameEngine engine;
    private final ClientConnection whitePlayer;
    private final ClientConnection blackPlayer;
    private final Object lock = new Object();
    private boolean closed = false;

    public GameSession(GameEngine engine, ClientConnection whitePlayer, ClientConnection blackPlayer) {
        this.engine = engine;
        this.whitePlayer = whitePlayer;
        this.blackPlayer = blackPlayer;
    }

    public void start() {
        synchronized (lock) {
            if (closed) {
                return;
            }
            engine.startNewGame();
            whitePlayer.send("WELCOME WHITE");
            blackPlayer.send("WELCOME BLACK");

            String initialBoard = engine.getBoardSnapshot().serialize();
            whitePlayer.send("START " + engine.getCurrentTurn() + " " + initialBoard);
            blackPlayer.send("START " + engine.getCurrentTurn() + " " + initialBoard);
        }
    }

    public void handleCommand(PlayerColor player, String line) {
        if (line == null) {
            handleDisconnect(player);
            return;
        }

        String trimmed = line.trim();
        if (trimmed.isEmpty()) {
            return;
        }

        if ("QUIT".equalsIgnoreCase(trimmed)) {
            handleDisconnect(player);
            return;
        }

        if (!trimmed.toUpperCase().startsWith("MOVE ")) {
            sendTo(player, "ERROR Nieznana komenda. Użyj MOVE A3-B4 lub QUIT");
            return;
        }

        String moveNotation = trimmed.substring(5).trim();
        Move move;
        try {
            move = Move.fromNotation(moveNotation);
        } catch (IllegalArgumentException e) {
            sendTo(player, "INVALID_MOVE " + e.getMessage());
            return;
        }

        synchronized (lock) {
            if (closed) {
                return;
            }
            MoveResult result = engine.applyMove(player, move);
            if (!result.isValid()) {
                sendTo(player, "INVALID_MOVE " + result.getReason());
                return;
            }

            String stateMsg = "STATE " + result.getNextTurn() + " " + result.getBoard().serialize();
            whitePlayer.send(stateMsg);
            blackPlayer.send(stateMsg);
        }
    }

    public void handleDisconnect(PlayerColor disconnectedPlayer) {
        synchronized (lock) {
            if (closed) {
                return;
            }
            closed = true;

            ClientConnection opponent = (disconnectedPlayer == PlayerColor.WHITE)
                    ? blackPlayer
                    : whitePlayer;
            if (opponent != null) {
                opponent.send("OPPONENT_DISCONNECTED");
            }

            if (whitePlayer != null) {
                whitePlayer.close();
            }
            if (blackPlayer != null) {
                blackPlayer.close();
            }
        }
    }

    private void sendTo(PlayerColor player, String message) {
        synchronized (lock) {
            if (closed) {
                return;
            }
            ClientConnection target = (player == PlayerColor.WHITE) ? whitePlayer : blackPlayer;
            if (target != null) {
                target.send(message);
            }
        }
    }
}