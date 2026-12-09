package com.checkers.net;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class CheckersNetworkTest {

    private static int findFreePort() throws IOException {
        try (ServerSocket socket = new ServerSocket(0)) {
            return socket.getLocalPort();
        }
    }

    @Test
    void shouldConnectTwoPlayersAndExchangeMoves() throws Exception {
        int port = findFreePort();
        CheckersServer server = new CheckersServer(port, StubGameEngine::new);

        Thread serverThread = new Thread(() -> {
            try {
                server.start();
            } catch (IOException ignored) {
            }
        });
        serverThread.setDaemon(true);
        serverThread.start();

        Thread.sleep(100);

        try (Socket whiteSocket = new Socket("127.0.0.1", port);
             BufferedReader whiteIn = new BufferedReader(new InputStreamReader(whiteSocket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter whiteOut = new PrintWriter(new OutputStreamWriter(whiteSocket.getOutputStream(), StandardCharsets.UTF_8), true);
             Socket blackSocket = new Socket("127.0.0.1", port);
             BufferedReader blackIn = new BufferedReader(new InputStreamReader(blackSocket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter blackOut = new PrintWriter(new OutputStreamWriter(blackSocket.getOutputStream(), StandardCharsets.UTF_8), true)) {

            whiteSocket.setSoTimeout(3000);
            blackSocket.setSoTimeout(3000);

            assertEquals("WAITING", whiteIn.readLine());

            assertEquals("WELCOME WHITE", whiteIn.readLine());
            assertEquals("WELCOME BLACK", blackIn.readLine());

            String whiteStart = whiteIn.readLine();
            String blackStart = blackIn.readLine();
            assertNotNull(whiteStart);
            assertTrue(whiteStart.startsWith("START WHITE "));
            assertEquals(whiteStart, blackStart);

            // Czarny próbuje ruszyć przed białym -> odrzucenie
            blackOut.println("MOVE B6-C5");
            String blackError = blackIn.readLine();
            assertNotNull(blackError);
            assertTrue(blackError.startsWith("INVALID_MOVE "), "Otrzymano: " + blackError);

            // Biały wykonuje ruch z ciemnego pola B3 na C4 -> obaj dostają STATE BLACK
            whiteOut.println("MOVE B3-C4");
            String whiteState = whiteIn.readLine();
            String blackState = blackIn.readLine();
            assertNotNull(whiteState);
            assertTrue(whiteState.startsWith("STATE BLACK "), "Otrzymano: " + whiteState);
            assertEquals(whiteState, blackState);

            // Czarny wychodzi -> biały dostaje powiadomienie
            blackOut.println("QUIT");
            assertEquals("OPPONENT_DISCONNECTED", whiteIn.readLine());
        } finally {
            serverThread.interrupt();
        }
    }

    @Test
    void shouldRenderBoardInConsoleFormat() {
        StubGameEngine engine = new StubGameEngine();
        String rendered = ConsoleBoardRenderer.render(engine.getBoardSnapshot().serialize());

        assertTrue(rendered.contains("A B C D E F G H"));
        assertTrue(rendered.contains("8 |"));
        assertTrue(rendered.contains("1 |"));
        assertTrue(rendered.contains("w"));
        assertTrue(rendered.contains("b"));
    }
}