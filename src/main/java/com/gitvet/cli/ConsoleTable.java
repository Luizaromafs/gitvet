package com.gitvet.cli;

import java.util.List;

/**
 * Renderiza tabelas ASCII alinhadas no terminal.
 */
public final class ConsoleTable {

    private ConsoleTable() {
    }

    public static void print(String[] headers, List<String[]> rows) {
        int cols = headers.length;
        int[] widths = new int[cols];
        for (int i = 0; i < cols; i++) {
            widths[i] = headers[i].length();
        }
        for (String[] row : rows) {
            for (int i = 0; i < cols; i++) {
                String value = row[i] == null ? "-" : row[i];
                if (value.length() > 36) {
                    value = value.substring(0, 33) + "...";
                    row[i] = value;
                }
                widths[i] = Math.max(widths[i], value.length());
            }
        }

        String border = buildBorder(widths);
        System.out.println(border);
        System.out.println(formatRow(headers, widths));
        System.out.println(border);
        if (rows.isEmpty()) {
            System.out.println("| (nenhum registro encontrado)");
        } else {
            for (String[] row : rows) {
                System.out.println(formatRow(row, widths));
            }
        }
        System.out.println(border);
    }

    private static String buildBorder(int[] widths) {
        StringBuilder sb = new StringBuilder("+");
        for (int w : widths) {
            sb.append("-".repeat(w + 2)).append("+");
        }
        return sb.toString();
    }

    private static String formatRow(String[] row, int[] widths) {
        StringBuilder sb = new StringBuilder("|");
        for (int i = 0; i < widths.length; i++) {
            String value = row[i] == null ? "-" : row[i];
            sb.append(" ").append(value).append(" ".repeat(widths[i] - value.length())).append(" |");
        }
        return sb.toString();
    }
}
