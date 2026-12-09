package com.checkers.net;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

import com.checkers.core.PlayerColor;

public class CheckersClient {

    private final String host;
    private final int port;
    private PlayerColor myColor;
    private PlayerColor currentTurn;

    public CheckersClient(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public void start() throws IOException {
        try (Socket socket = new Socket(host, port);
             BufferedReader serverIn = new BufferedReader(
                     new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter serverOut = new PrintWriter(
                     new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
             Scanner consoleIn = new Scanner(System.in)) {

            System.out.println("Połączono z serwerem " + host + ":" + port);

            Thread listenerThread = new Thread(() -> listenToServer(serverIn));
            listenerThread.setDaemon(true);
            listenerThread.start();

            while (consoleIn.hasNextLine()) {
                String input = consoleIn.nextLine().trim();
                if (input.isEmpty()) {
                    continue;
                }
                if ("QUIT".equalsIgnoreCase(input)) {
                    serverOut.println("QUIT");
                    break;
                }
                if (input.toUpperCase().startsWith("MOVE ")) {
                    serverOut.println(input);
                } else {
                    serverOut.println("MOVE " + input);
                }
            }
        }
    }

    private void listenToServer(BufferedReader serverIn) {
        try {
            String line;
            while ((line = serverIn.readLine()) != null) {
                handleServerMessage(line);
            }
            System.out.println("\nRozłączono z serwerem.");
        } catch (IOException e) {
            System.out.println("\nUtracono połączenie z serwerem.");
        }
    }

    private void handleServerMessage(String line) {
        if (line.startsWith("WELCOME ")) {
            myColor = PlayerColor.valueOf(line.substring(8).trim());
            System.out.println("Twój kolor to: " + myColor);
        } else if ("WAITING".equals(line)) {
            System.out.println("Czekamy na drugiego gracza...");
        } else if (line.startsWith("START ")) {
            String[] parts = line.split(" ", 3);
            if (parts.length >= 3) {
                currentTurn = PlayerColor.valueOf(parts[1]);
                System.out.println("=== GRA ROZPOCZĘTA ===");
                System.out.println(ConsoleBoardRenderer.render(parts[2]));
                printTurnPrompt();
            }
        } else if (line.startsWith("STATE ")) {
            String[] parts = line.split(" ", 3);
            if (parts.length >= 3) {
                currentTurn = PlayerColor.valueOf(parts[1]);
                System.out.println(ConsoleBoardRenderer.render(parts[2]));
                printTurnPrompt();
            }
        } else if (line.startsWith("INVALID_MOVE ")) {
            System.out.println("Ruch odrzucony: " + line.substring(13));
            printTurnPrompt();
        } else if ("OPPONENT_DISCONNECTED".equals(line)) {
            System.out.println("Przeciwnik rozłączył się. Koniec gry.");
        } else if (line.startsWith("ERROR ")) {
            System.out.println("Błąd serwera: " + line.substring(6));
        } else {
            System.out.println("[Serwer] " + line);
        }
    }

    private void printTurnPrompt() {
        if (currentTurn == myColor) {
            System.out.println("Twoja tura (" + myColor + "). Wpisz ruch np. A3-B4 lub QUIT:");
        } else {
            System.out.println("Tura przeciwnika (" + currentTurn + "). Czekaj...");
        }
    }

    public static void main(String[] args) throws IOException {
        String host = (args.length > 0) ? args[0] : "127.0.0.1";
        int port = (args.length > 1) ? Integer.parseInt(args[1]) : 50000;
        new CheckersClient(host, port).start();
    }
}