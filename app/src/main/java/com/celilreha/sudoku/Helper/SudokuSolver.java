package com.celilreha.sudoku.Helper;

/**
 * Validates moves and solves 9x9 Sudoku puzzles using recursive backtracking.
 */
public class SudokuSolver {

    public static boolean isValidMove(char[] board, int row, int col, char val) {
        if (val < '1' || val > '9') return false;

        // Check row
        for (int c = 0; c < 9; c++) {
            if (c != col && board[row * 9 + c] == val) {
                return false;
            }
        }

        // Check column
        for (int r = 0; r < 9; r++) {
            if (r != row && board[r * 9 + col] == val) {
                return false;
            }
        }

        // Check 3x3 box
        int boxStartRow = (row / 3) * 3;
        int boxStartCol = (col / 3) * 3;
        for (int r = boxStartRow; r < boxStartRow + 3; r++) {
            for (int c = boxStartCol; c < boxStartCol + 3; c++) {
                if ((r != row || c != col) && board[r * 9 + c] == val) {
                    return false;
                }
            }
        }

        return true;
    }

    public static String solve(String unsolvedPuzzle) {
        if (unsolvedPuzzle == null || unsolvedPuzzle.length() != 81) {
            return null;
        }

        char[] board = unsolvedPuzzle.toCharArray();
        if (solveBacktrack(board)) {
            return new String(board);
        }
        return null;
    }

    private static boolean solveBacktrack(char[] board) {
        int emptyIdx = -1;
        for (int i = 0; i < 81; i++) {
            if (board[i] == '0' || board[i] == '.') {
                emptyIdx = i;
                break;
            }
        }

        if (emptyIdx == -1) {
            return true; // All cells filled
        }

        int row = emptyIdx / 9;
        int col = emptyIdx % 9;

        for (char num = '1'; num <= '9'; num++) {
            if (isValidMove(board, row, col, num)) {
                board[emptyIdx] = num;
                if (solveBacktrack(board)) {
                    return true;
                }
                board[emptyIdx] = '0';
            }
        }

        return false;
    }
}
