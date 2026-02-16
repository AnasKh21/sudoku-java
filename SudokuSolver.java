public class SudokuSolver {

    private static final int GRID_SIZE = 9;

    public static int[][] sampleBoard() {
        return new int[][]{
                {0, 0, 0, 0, 0, 0, 1, 0, 0},
                {0, 8, 1, 0, 9, 3, 0, 4, 5},
                {4, 0, 0, 0, 5, 0, 0, 3, 2},

                {9, 0, 0, 5, 0, 4, 0, 7, 8},
                {0, 5, 8, 3, 0, 0, 0, 0, 9},
                {0, 0, 0, 8, 2, 0, 0, 0, 0},

                {5, 0, 0, 2, 7, 0, 0, 8, 4},
                {6, 0, 4, 1, 3, 8, 2, 0, 7},
                {8, 0, 2, 9, 0, 0, 6, 0, 0}
        };
    }

    public static boolean[][] fixedFrom(int[][] board) {
        boolean[][] fixed = new boolean[GRID_SIZE][GRID_SIZE];
        for (int r = 0; r < GRID_SIZE; r++) {
            for (int c = 0; c < GRID_SIZE; c++) {
                fixed[r][c] = board[r][c] != 0;
            }
        }
        return fixed;
    }

    private static boolean isNumberInRow(int[][] grid, int number, int rowNumber) {
        for (int c = 0; c < GRID_SIZE; c++) {
            if (grid[rowNumber][c] == number) return true;
        }
        return false;
    }

    private static boolean isNumberInColumn(int[][] grid, int number, int colNumber) {
        for (int r = 0; r < GRID_SIZE; r++) {
            if (grid[r][colNumber] == number) return true;
        }
        return false;
    }

    private static boolean isNumberInBox(int[][] grid, int number, int row, int col) {
        int rowBoxStart = row - (row % 3);
        int colBoxStart = col - (col % 3);

        for (int r = rowBoxStart; r < rowBoxStart + 3; r++) {
            for (int c = colBoxStart; c < colBoxStart + 3; c++) {
                if (grid[r][c] == number) return true;
            }
        }
        return false;
    }

    public static boolean isValidPlacement(int[][] grid, int number, int row, int col) {
        return !isNumberInRow(grid, number, row)
                && !isNumberInColumn(grid, number, col)
                && !isNumberInBox(grid, number, row, col);
    }

    public static boolean placeNumber(int[][] grid, int number, int row, int col) {
        if (number < 1 || number > 9) return false;
        if (grid[row][col] != 0) return false;
        if (!isValidPlacement(grid, number, row, col)) return false;

        grid[row][col] = number;
        return true;
    }

    public static boolean isSolved(int[][] grid) {
        for (int row = 0; row < GRID_SIZE; row++) {
            for (int col = 0; col < GRID_SIZE; col++) {
                int v = grid[row][col];
                if (v == 0) return false;

                grid[row][col] = 0;
                boolean valid = isValidPlacement(grid, v, row, col);
                grid[row][col] = v;

                if (!valid) return false;
            }
        }
        return true;
    }
}
