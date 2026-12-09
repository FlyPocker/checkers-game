package com.checkers.net;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Supplier;

import com.checkers.core.CheckersEngine;
import com.checkers.core.GameEngine;
import com.checkers.core.PlayerColor;

public class CheckersServer {
    private final int port;
    private final Supplier<GameEngine> engineSupplier;
    private final ExecutorService pool = Executors.newCachedThreadPool();
    private volatile ServerSocket serverSocket;

    public CheckersServer(int port, Supplier<GameEngine> engineSupplier) {
        this.port = port;
        this.engineSupplier = engineSupplier;
    }

    public void start() throws IOException {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            this.serverSocket = serverSocket;
            System.out.println("Serwer warcabów nasłuchuje na porcie " + serverSocket.getLocalPort());
            while (!serverSocket.isClosed()) {
                Socket s1 = serverSocket.accept();
                ClientConnection white = new ClientConnection(s1);
                white.send("WAITING");

                Socket s2 = serverSocket.accept();
                ClientConnection black = new ClientConnection(s2);

                GameSession session = new GameSession(engineSupplier.get(), white, black);
                session.start();

                pool.submit(() -> listenClient(session, PlayerColor.WHITE, white));
                pool.submit(() -> listenClient(session, PlayerColor.BLACK, black));
            }
        } finally {
            pool.shutdownNow();
        }
    }

    public void stop() {
        ServerSocket ss = this.serverSocket;
        if (ss != null && !ss.isClosed()) {
            try {
                ss.close();
            } catch (IOException ignored) {
            }
        }
        pool.shutdownNow();
    }

    private void listenClient(GameSession session, PlayerColor color, ClientConnection conn) {
        try {
            String line;
            while ((line = conn.readLine()) != null) {
                session.handleCommand(color, line);
            }
            session.handleDisconnect(color);
        } catch (IOException e) {
            session.handleDisconnect(color);
        }
    }

    public static void main(String[] args) throws IOException {
        int port = (args.length > 0) ? Integer.parseInt(args[0]) : 50000;
        CheckersServer server = new CheckersServer(port, CheckersEngine::new);
        server.start();
    }
}