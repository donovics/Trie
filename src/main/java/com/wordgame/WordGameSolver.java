package com.wordgame;

import java.util.Set;
import java.util.TreeSet;

public class WordGameSolver {

    // 8 directions: diagonals + cardinal
    private static final int[] DR = {-1, -1, -1, 0, 0, 1, 1, 1};
    private static final int[] DC = {-1, 0, 1, -1, 1, -1, 0, 1};
    private static final int MIN_WORD_LENGTH = 3;

    private final Trie trie;

    public WordGameSolver(Trie trie) {
        this.trie = trie;
    }

    public Set<String> solve(char[][] board) {
        int rows = board.length;
        int cols = board[0].length;
        Set<String> found = new TreeSet<>();
        boolean[][] visited = new boolean[rows][cols];

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                dfs(board, visited, r, c, rows, cols, trie.getRoot(), new StringBuilder(), found);
            }
        }
        return found;
    }

    private void dfs(char[][] board, boolean[][] visited, int r, int c,
                     int rows, int cols, TrieNode node, StringBuilder current, Set<String> found) {
        char ch = board[r][c];
        TrieNode next = node.children.get(ch);

        // Prune: no word in the dictionary starts with this prefix
        if (next == null) return;

        current.append(ch);
        visited[r][c] = true;

        if (next.isEndOfWord && current.length() >= MIN_WORD_LENGTH) {
            found.add(current.toString());
        }

        for (int d = 0; d < 8; d++) {
            int nr = r + DR[d];
            int nc = c + DC[d];
            if (nr >= 0 && nr < rows && nc >= 0 && nc < cols && !visited[nr][nc]) {
                dfs(board, visited, nr, nc, rows, cols, next, current, found);
            }
        }

        current.deleteCharAt(current.length() - 1);
        visited[r][c] = false;
    }
}
