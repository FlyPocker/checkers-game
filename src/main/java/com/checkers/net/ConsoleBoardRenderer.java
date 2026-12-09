package com.checkers.net;

public class ConsoleBoardRenderer {

    private ConsoleBoardRenderer() {
    }

    public static String render(String serializedBoard) {
        if (serializedBoard == null || serializedBoard.length() != 64) {
            return "Niepoprawny stan planszy: " + serializedBoard;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("    A B C D E F G H\n");
        sb.append("  +-----------------+\n");

        for (int row = 7; row >= 0; row--) {
            sb.append(row + 1).append(" | ");
            for (int col = 0; col < 8; col++) {
                char ch = serializedBoard.charAt(row * 8 + col);
                sb.append(formatCell(ch, row, col)).append(' ');
            }
            sb.append("| ").append(row + 1).append('\n');
        }

        sb.append("  +-----------------+\n");
        sb.append("    A B C D E F G H");
        return sb.toString();
    }

    private static String formatCell(char ch, int row, int col) {
        if (ch == 'w' || ch == 'W' || ch == 'b' || ch == 'B') {
            return String.valueOf(ch);
        }
        boolean darkSquare = ((row + col) % 2 == 1);
        return darkSquare ? "." : " ";
    }
}