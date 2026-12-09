package com.checkers.net;

import com.checkers.core.CheckersEngine;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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
    void shouldPlayMovesCapturePieceAndHandleDisconnectWithRealEngine() throws Exception {
        int port = findFreePort();
        CheckersServer server = new CheckersServer(port, CheckersEngine::new);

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

            // Sprawdzenie parsowania protokołu
            String[] startParts = whiteStart.split(" ", 3);
            assertEquals(3, startParts.length);
            assertEquals(8, startParts[2].split(";", -1).length);

            // Czarny próbuje ruszyć przed białym -> odrzucenie przez CheckersEngine
            blackOut.println("MOVE D6-C5");
            String outOfTurn = blackIn.readLine();
            assertNotNull(outOfTurn);
            assertTrue(outOfTurn.startsWith("INVALID_MOVE "), "Otrzymano: " + outOfTurn);

            // Biały próbuje ruszyć z jasnego pola B3 -> odrzucenie przez MoveValidator
            whiteOut.println("MOVE B3-C4");
            String lightSquareError = whiteIn.readLine();
            assertNotNull(lightSquareError);
            assertTrue(lightSquareError.startsWith("INVALID_MOVE "), "Otrzymano: " + lightSquareError);

            // Biały wykonuje legalny ruch A3-B4 -> obaj dostają STATE BLACK
            whiteOut.println("MOVE A3-B4");
            String state1W = whiteIn.readLine();
            String state1B = blackIn.readLine();
            assertNotNull(state1W);
            assertTrue(state1W.startsWith("STATE BLACK "), "Otrzymano: " + state1W);
            assertEquals(state1W, state1B);

            // Czarny wykonuje legalny ruch D6-C5 (podstawia piona pod bicie) -> obaj dostają STATE WHITE
            blackOut.println("MOVE D6-C5");
            String state2W = whiteIn.readLine();
            String state2B = blackIn.readLine();
            assertNotNull(state2W);
            assertTrue(state2W.startsWith("STATE WHITE "), "Otrzymano: " + state2W);
            assertEquals(state2W, state2B);

            // Biały wykonuje bicie B4-D6 (zbija C5) -> weryfikacja stanu planszy w komunikacie STATE
            whiteOut.println("MOVE B4-D6");
            String captureStateW = whiteIn.readLine();
            String captureStateB = blackIn.readLine();
            assertNotNull(captureStateW);
            assertTrue(captureStateW.startsWith("STATE BLACK "), "Otrzymano: " + captureStateW);
            assertEquals(captureStateW, captureStateB);

            String serializedAfterCapture = captureStateW.split(" ", 3)[2];
            String[] rows = serializedAfterCapture.split(";", -1);
            // Wiersz 6 (indeks 2 od góry): D6 (kolumna 3) ma teraz białego piona 'w'
            assertEquals('w', rows[2].charAt(3));
            // Wiersz 5 (indeks 3 od góry): C5 (kolumna 2) został zbity -> puste ciemne pole '.'
            assertEquals('.', rows[3].charAt(2));
            // Wiersz 4 (indeks 4 od góry): B4 (kolumna 1) jest puste -> '.'
            assertEquals('.', rows[4].charAt(1));

            // Czarny wpisuje QUIT -> biały dostaje powiadomienie o rozłączeniu
            blackOut.println("QUIT");
            assertEquals("OPPONENT_DISCONNECTED", whiteIn.readLine());
        } finally {
            server.stop();
        }
    }

    @Test
    void shouldRenderRealEngineBoardInConsoleFormat() {
        CheckersEngine engine = new CheckersEngine();
        String serialized = engine.getBoardSnapshot().serialize();
        String rendered = ConsoleBoardRenderer.render(serialized);

        assertFalse(rendered.startsWith("Niepoprawny stan planszy"));
        assertTrue(rendered.contains("A B C D E F G H"));
        assertTrue(rendered.contains("8 |   b   b   b   b | 8"));
        assertTrue(rendered.contains("4 |   .   .   .   . | 4"));
        assertTrue(rendered.contains("1 | w   w   w   w   | 1"));
    }

    @Test
    void shouldRejectMalformedBoardStringInRenderer() {
        assertTrue(ConsoleBoardRenderer.render("za_krotki").startsWith("Niepoprawny stan planszy"));
        assertTrue(ConsoleBoardRenderer.render(null).startsWith("Niepoprawny stan planszy"));
    }
}