package com.dwelguisz.base;

import java.util.HashSet;
import java.util.Set;

public class Matrix {
    private static final double EPSILON = 1e-9;

    public static final Integer[][] ROTATION_MATRIX_2D_0 = {{1, 0}, {0, 1}};
    public static final Integer[][] ROTATION_MATRIX_2D_90 = {{0, 1}, {-1, 0}};
    public static final Integer[][] ROTATION_MATRIX_2D_180 = {{-1, 0}, {0, -1}};
    public static final Integer[][] ROTATION_MATRIX_2D_270 = {{0, -1}, {1, 0}};

    public static final Integer[][] ROTATION_MATRIX_3D_ROLL_0 = {{1, 0, 0}, {0, 1, 0}, {0, 0, 1}};
    public static final Integer[][] ROTATION_MATRIX_3D_ROLL_90 = {{1, 0, 0}, {0, 0, -1}, {0, 1, 0}};
    public static final Integer[][] ROTATION_MATRIX_3D_ROLL_180 = {{1, 0, 0}, {0, -1, 0}, {0, 0, -1}};
    public static final Integer[][] ROTATION_MATRIX_3D_ROLL_270 = {{1, 0, 0}, {0, 0, 1}, {0, -1, 0}};

    public static final Integer[][] ROTATION_MATRIX_3D_PITCH_0 = {{1, 0, 0}, {0, 1, 0}, {0, 0, 1}};
    public static final Integer[][] ROTATION_MATRIX_3D_PITCH_90 = {{0, 0, 1}, {0, 1, 0}, {-1, 0, 0}};
    public static final Integer[][] ROTATION_MATRIX_3D_PITCH_180 = {{-1, 0, 0}, {0, 1, 0}, {0, 0, -1}};
    public static final Integer[][] ROTATION_MATRIX_3D_PITCH_270 = {{0, 0, -1}, {0, 1, 0}, {1, 0, 0}};

    public static final Integer[][] ROTATION_MATRIX_3D_YAW_0 = {{1, 0, 0}, {0, 1, 0}, {0, 0, 1}};
    public static final Integer[][] ROTATION_MATRIX_3D_YAW_90 = {{0, -1, 0}, {1, 0, 0}, {0, 0, 1}};
    public static final Integer[][] ROTATION_MATRIX_3D_YAW_180 = {{-1, 0, 0}, {0, -1, 0}, {0, 0, 1}};
    public static final Integer[][] ROTATION_MATRIX_3D_YAW_270 = {{0, 1, 0}, {-1, 0, 0}, {0, 0, 1}};

    public static final Set<Integer[][]> ROTATION_2D = Set.of(
            ROTATION_MATRIX_2D_0,
            ROTATION_MATRIX_2D_90,
            ROTATION_MATRIX_2D_180,
            ROTATION_MATRIX_2D_270
    );

    public static final Set<Integer[][]> ROTATION_3D;

    static {
        Set<Integer[][]> rollSet = Set.of(
                ROTATION_MATRIX_3D_ROLL_0,
                ROTATION_MATRIX_3D_ROLL_90,
                ROTATION_MATRIX_3D_ROLL_180,
                ROTATION_MATRIX_3D_ROLL_270
        );
        Set<Integer[][]> pitchSet = Set.of(
                ROTATION_MATRIX_3D_PITCH_0,
                ROTATION_MATRIX_3D_PITCH_90,
                ROTATION_MATRIX_3D_PITCH_180,
                ROTATION_MATRIX_3D_PITCH_270
        );
        Set<Integer[][]> yawSet = Set.of(
                ROTATION_MATRIX_3D_YAW_0,
                ROTATION_MATRIX_3D_YAW_90,
                ROTATION_MATRIX_3D_YAW_180,
                ROTATION_MATRIX_3D_YAW_270
        );
        ROTATION_3D = new HashSet<>();
        for (Integer[][] roll : rollSet) {
            for (Integer[][] pitch : pitchSet) {
                for (Integer[][] yaw : yawSet) {
                    ROTATION_3D.add(multiply(multiply(roll, pitch), yaw));
                }
            }
        }
    }

    private final double[][] matrix;

    public Matrix(double[][] matrix) {
        int rows = matrix.length;
        this.matrix = new double[rows][];
        for (int i = 0; i < rows; i++) {
            this.matrix[i] = matrix[i].clone();
        }
    }

    public Matrix(Double[][] matrix) {
        int rows = matrix.length;
        this.matrix = new double[rows][matrix[0].length];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < matrix[i].length; j++) {
                this.matrix[i][j] = matrix[i][j];
            }
        }
    }

    public static Integer[][] multiply(Integer[][] matrixA, Integer[][] matrixB) {
        int rowsA = matrixA.length;
        int colsA = matrixA[0].length;
        int rowsB = matrixB.length;
        int colsB = matrixB[0].length;
        if (colsA != rowsB) {
            throw new IllegalArgumentException("Incompatible matrix dimensions: " + rowsA + "x" + colsA + " and " + rowsB + "x" + colsB);
        }

        Integer[][] result = new Integer[rowsA][colsB];
        for (int i = 0; i < rowsA; i++) {
            for (int j = 0; j < colsB; j++) {
                int sum = 0;
                for (int k = 0; k < colsA; k++) {
                    sum += matrixA[i][k] * matrixB[k][j];
                }
                result[i][j] = sum;
            }
        }
        return result;
    }

    public void swapRow(int rowA, int rowB) {
        if (rowA == rowB) {
            return;
        }
        double[] temp = matrix[rowA];
        matrix[rowA] = matrix[rowB];
        matrix[rowB] = temp;
    }

    /**
     * Converts this matrix (assumed augmented [A | b]) to reduced row echelon form
     * using partial pivoting. Returns the pivot column count (rank of A).
     */
    public int gaussJordanElimination() {
        int rows = matrix.length;
        int cols = matrix[0].length;
        int unknowns = cols - 1;
        int pivotRow = 0;

        for (int col = 0; col < unknowns && pivotRow < rows; col++) {
            int bestRow = pivotRow;
            double bestVal = Math.abs(matrix[pivotRow][col]);
            for (int r = pivotRow + 1; r < rows; r++) {
                double candidate = Math.abs(matrix[r][col]);
                if (candidate > bestVal) {
                    bestVal = candidate;
                    bestRow = r;
                }
            }

            if (bestVal <= EPSILON) {
                continue;
            }

            swapRow(pivotRow, bestRow);

            double pivot = matrix[pivotRow][col];
            for (int c = col; c < cols; c++) {
                matrix[pivotRow][c] /= pivot;
            }

            for (int r = 0; r < rows; r++) {
                if (r == pivotRow) {
                    continue;
                }
                double factor = matrix[r][col];
                if (Math.abs(factor) <= EPSILON) {
                    continue;
                }
                for (int c = col; c < cols; c++) {
                    matrix[r][c] -= factor * matrix[pivotRow][c];
                }
            }

            pivotRow++;
        }

        return pivotRow;
    }

    /**
     * Solves A * x = b for a square or full-column-rank system using pivoted Gauss-Jordan.
     */
    public static double[] solveLinearSystem(double[][] a, double[] b) {
        int rows = a.length;
        if (rows == 0 || b.length != rows) {
            throw new IllegalArgumentException("Invalid system dimensions");
        }
        int cols = a[0].length;

        double[][] aug = new double[rows][cols + 1];
        for (int i = 0; i < rows; i++) {
            if (a[i].length != cols) {
                throw new IllegalArgumentException("Ragged coefficient matrix");
            }
            System.arraycopy(a[i], 0, aug[i], 0, cols);
            aug[i][cols] = b[i];
        }

        Matrix solver = new Matrix(aug);
        int rank = solver.gaussJordanElimination();

        // Check for inconsistent rows: [0 ... 0 | non-zero]
        for (int r = rank; r < rows; r++) {
            if (Math.abs(solver.matrix[r][cols]) > EPSILON) {
                throw new IllegalStateException("Linear system is inconsistent (no solution)");
            }
        }

        if (rank < cols) {
            throw new IllegalStateException("Linear system is underdetermined (rank " + rank + " < " + cols + ")");
        }

        double[] solution = new double[cols];
        for (int i = 0; i < cols; i++) {
            solution[i] = Math.abs(solver.matrix[i][cols]) <= EPSILON ? 0.0 : solver.matrix[i][cols];
        }
        return solution;
    }

    public double getValueAtRowColumn(int row, int column) {
        return matrix[row][column];
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (double[] row : matrix) {
            for (double val : row) {
                sb.append(val).append("   ");
            }
            sb.append('\n');
        }
        return sb.toString();
    }
}