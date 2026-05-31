package com.wordgame;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Scanner;
import java.util.Set;

public class Main {

    public static void main(String[] args) throws IOException {
        System.out.println("=== Word Game Solver (Trie-powered) ===");
        System.out.println("Loading dictionary...");
        Trie trie = new Trie();
        int wordCount = loadDictionary(trie);
        System.out.printf("Dictionary loaded: %,d words.%n%n", wordCount);

        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("Enter board dimensions as 'rows cols' (e.g. '4 4'), or 'quit' to exit:");
            String line = scanner.nextLine().trim();

            if (line.equalsIgnoreCase("quit")) break;

            String[] parts = line.split("\\s+");
            if (parts.length != 2) {
                System.out.println("Please enter exactly two numbers.");
                continue;
            }

            int rows, cols;
            try {
                rows = Integer.parseInt(parts[0]);
                cols = Integer.parseInt(parts[1]);
            } catch (NumberFormatException e) {
                System.out.println("Invalid numbers. Try again.");
                continue;
            }

            if (rows < 2 || cols < 2 || rows > 10 || cols > 10) {
                System.out.println("Board dimensions must be between 2 and 10.");
                continue;
            }

            char[][] board = new char[rows][cols];
            System.out.printf("Enter %d row(s) of exactly %d letter(s) each:%n", rows, cols);

            boolean valid = true;
            for (int r = 0; r < rows; r++) {
                String rowLine = scanner.nextLine().trim().toLowerCase().replaceAll("\\s+", "");
                if (rowLine.length() != cols || !rowLine.matches("[a-z]+")) {
                    System.out.printf("Row %d must contain exactly %d letters (a-z). Start over.%n", r + 1, cols);
                    valid = false;
                    break;
                }
                for (int c = 0; c < cols; c++) {
                    board[r][c] = rowLine.charAt(c);
                }
            }
            if (!valid) continue;

            System.out.println("\nBoard:");
            for (char[] row : board) {
                for (char ch : row) System.out.printf(" %c", Character.toUpperCase(ch));
                System.out.println();
            }

            WordGameSolver solver = new WordGameSolver(trie);
            Set<String> words = solver.solve(board);

            if (words.isEmpty()) {
                System.out.println("\nNo words found.");
            } else {
                System.out.printf("%nFound %d word(s):%n", words.size());
                int longest = words.stream().mapToInt(String::length).max().orElse(0);
                for (String w : words) {
                    System.out.printf("  %-" + longest + "s  (%d letters)%n", w, w.length());
                }
            }
            System.out.println();
        }

        System.out.println("Goodbye!");
    }

    private static int loadDictionary(Trie trie) throws IOException {
        InputStream is = Main.class.getResourceAsStream("/dictionary.txt");
        if (is == null) {
            System.err.println("Error: dictionary.txt not found in resources.");
            return 0;
        }
        int count = 0;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
            String word;
            while ((word = reader.readLine()) != null) {
                word = word.trim().toLowerCase();
                if (!word.isEmpty() && word.matches("[a-z]+")) {
                    trie.insert(word);
                    count++;
                }
            }
        }
        return count;
    }
}
