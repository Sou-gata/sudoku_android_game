package com.sougata.sudoku;

import com.sougata.Constants;

public class Sudoku {

    private final SudokuQuestionAnswer sudokuQuestionAnswer;

    public Sudoku(int level) {
        sudokuQuestionAnswer = sudokuGen(level);
    }

    public static boolean isColSafe(int[][] grid, int col, int value) {
        for (int row = 0; row < Constants.GRID_SIZE; row++) {
            if (grid[row][col] == value) {
                return false;
            }
        }
        return true;
    }

    public static boolean isRowSafe(int[][] grid, int row, int value) {
        for (int col = 0; col < Constants.GRID_SIZE; col++) {
            if (grid[row][col] == value) {
                return false;
            }
        }
        return true;
    }

    public static boolean isBoxSafe(int[][] grid, int boxRow, int boxCol, int value) {
        for (int row = 0; row < Constants.BOX_SIZE; row++) {
            for (int col = 0; col < Constants.BOX_SIZE; col++) {
                if (grid[row + boxRow][col + boxCol] == value) {
                    return false;
                }
            }
        }
        return true;
    }

    public static boolean isSafe(int[][] grid, int row, int col, int value) {
        int gridRow = row - (row % 3);
        int gridCol = col - (col % 3);
        return isColSafe(grid, col, value) && isRowSafe(grid, row, value) && isBoxSafe(grid, gridRow, gridCol, value);
    }

    private boolean findUnassignedPos(int[][] grid, Pos pos) {
        for (int row = 0; row < Constants.GRID_SIZE; row++) {
            for (int col = 0; col < Constants.GRID_SIZE; col++) {
                if (grid[row][col] == Constants.UNASSIGNED) {
                    pos.row = row;
                    pos.col = col;
                    return false;
                }
            }
        }
        return true;
    }

    private int[] shuffleArray() {
        int[] shuffledArray = new int[Constants.NUMBERS.length];
        System.arraycopy(Constants.NUMBERS, 0, shuffledArray, 0, Constants.NUMBERS.length);
        int currIndex = Constants.NUMBERS.length;
        while (currIndex != 0) {
            int randIndex = (int) (Math.floor(Math.random() * currIndex));
            currIndex--;

            int temp = shuffledArray[currIndex];
            shuffledArray[currIndex] = shuffledArray[randIndex];
            shuffledArray[randIndex] = temp;
        }
        return shuffledArray;
    }

    public boolean isGridFull(int[][] grid) {
        for (int[] row : grid) {
            for (int element : row) {
                if (element == Constants.UNASSIGNED) {
                    return false;
                }
            }
        }
        return true;
    }

    private boolean sudokuCreate(int[][] grid) {
        Pos unassignedPos = new Pos(0, 0);
        if (findUnassignedPos(grid, unassignedPos)) {
            return true;
        }
        int[] numberList = shuffleArray();

        int row = unassignedPos.row;
        int col = unassignedPos.col;

        for (int num : numberList) {
            if (isSafe(grid, row, col, num)) {
                grid[row][col] = num;
                if (sudokuCreate(grid)) {
                    return true;
                }
                grid[row][col] = Constants.UNASSIGNED;
            }
        }
        return false;
    }

    /**
     * Counts solutions up to {@code limit} using MRV cell selection for fast pruning.
     */
    private int countSolutions(int[][] grid, int limit) {
        int bestRow = -1;
        int bestCol = -1;
        int bestCount = Constants.GRID_SIZE + 1;

        for (int row = 0; row < Constants.GRID_SIZE; row++) {
            for (int col = 0; col < Constants.GRID_SIZE; col++) {
                if (grid[row][col] == Constants.UNASSIGNED) {
                    int candidates = 0;
                    for (int num = 1; num <= Constants.GRID_SIZE; num++) {
                        if (isSafe(grid, row, col, num)) {
                            candidates++;
                        }
                    }
                    if (candidates == 0) {
                        return 0;
                    }
                    if (candidates < bestCount) {
                        bestCount = candidates;
                        bestRow = row;
                        bestCol = col;
                        if (bestCount == 1) {
                            break;
                        }
                    }
                }
            }
            if (bestCount == 1) {
                break;
            }
        }

        if (bestRow == -1) {
            return 1;
        }

        int count = 0;
        for (int num = 1; num <= Constants.GRID_SIZE; num++) {
            if (isSafe(grid, bestRow, bestCol, num)) {
                grid[bestRow][bestCol] = num;
                count += countSolutions(grid, limit - count);
                grid[bestRow][bestCol] = Constants.UNASSIGNED;
                if (count >= limit) {
                    return count;
                }
            }
        }
        return count;
    }

    private int[] shuffledCellIndices() {
        int totalCells = Constants.GRID_SIZE * Constants.GRID_SIZE;
        int[] indices = new int[totalCells];
        for (int i = 0; i < totalCells; i++) {
            indices[i] = i;
        }
        for (int i = totalCells - 1; i > 0; i--) {
            int randIndex = (int) (Math.random() * (i + 1));
            int temp = indices[i];
            indices[i] = indices[randIndex];
            indices[randIndex] = temp;
        }
        return indices;
    }

    public static int[][] removeCellsFromSolved(int[][] grid, int level) {
        return new Sudoku().removeCells(grid, level);
    }

    private Sudoku() {
        this.sudokuQuestionAnswer = null;
    }

    private int[][] removeCells(int[][] grid, int level) {
        int[][] res = new int[grid.length][grid.length];
        for (int i = 0; i < grid.length; i++) {
            System.arraycopy(grid[i], 0, res[i], 0, grid[0].length);
        }
        // A 9x9 Sudoku requires at least 17 clues (at most 64 removed cells) for a unique solution.
        int targetRemovals = Math.min(level, Constants.GRID_SIZE * Constants.GRID_SIZE - 17);
        int removed = 0;
        for (int idx : shuffledCellIndices()) {
            if (removed >= targetRemovals) {
                break;
            }
            int row = idx / Constants.GRID_SIZE;
            int col = idx % Constants.GRID_SIZE;
            int backup = res[row][col];
            res[row][col] = Constants.UNASSIGNED;
            if (countSolutions(res, 2) == 1) {
                removed++;
            } else {
                res[row][col] = backup;
            }
        }
        return res;
    }

    public SudokuQuestionAnswer sudokuGen(int level) {
        int[][] sudoku = new int[Constants.GRID_SIZE][Constants.GRID_SIZE];
        sudokuCreate(sudoku);
        int[][] question = removeCells(sudoku, level);
        return new SudokuQuestionAnswer(question, sudoku);
    }

    public SudokuQuestionAnswer getQuestionAnswer() {
        return sudokuQuestionAnswer;
    }

    public static class SudokuQuestionAnswer{
        public int[][] question;
        public int[][] answer;

        SudokuQuestionAnswer(int[][] question, int[][] answer) {
            this.question = question;
            this.answer = answer;
        }
    }
}
