package com.checkers.net;

public class ConsoleBoardRenderer {

    private ConsoleBoardRenderer() {
    }

    public static String render(String serializedBoard) {
        if (serializedBoard == null) {
            return "Niepoprawny stan planszy: null";
        }

        String[] rows = serializedBoard.split(";", -1);
        if (rows.length != 8) {
            return "Niepoprawny stan planszy: " + serializedBoard;
        }
        for (String row : rows) {
            if (row.length() != 8) {
                return "Niepoprawny stan planszy: " + serializedBoard;
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append("    A B C D E F G H\n");
        sb.append("  +-----------------+\n");

        for (int i = 0; i < 8; i++) {
            int displayRow = 8 - i;
            String rowStr = rows[i];
            sb.append(displayRow).append(" | ");
            for (int col = 0; col < 8; col++) {
                sb.append(rowStr.charAt(col)).append(' ');
            }
            sb.append("| ").append(displayRow).append('\n');
        }

        sb.append("  +-----------------+\n");
        sb.append("    A B C D E F G H");
        return sb.toString();
    }
}