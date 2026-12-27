package com.dwelguisz.base;

import java.math.BigInteger;
import java.util.Objects;

public final class RationalLinearSolver {

    public static final class BigFraction implements Comparable<BigFraction> {
        public static final BigFraction ZERO = new BigFraction(BigInteger.ZERO, BigInteger.ONE);
        public static final BigFraction ONE = new BigFraction(BigInteger.ONE, BigInteger.ONE);

        private final BigInteger num;
        private final BigInteger den;

        private BigFraction(BigInteger numerator, BigInteger denominator) {
            if (denominator.signum() == 0) {
                throw new ArithmeticException("Denominator cannot be zero");
            }
            if (denominator.signum() < 0) {
                numerator = numerator.negate();
                denominator = denominator.negate();
            }
            if (numerator.signum() == 0) {
                this.num = BigInteger.ZERO;
                this.den = BigInteger.ONE;
            } else {
                BigInteger g = numerator.gcd(denominator);
                this.num = numerator.divide(g);
                this.den = denominator.divide(g);
            }
        }

        public static BigFraction of(long numerator) {
            return new BigFraction(BigInteger.valueOf(numerator), BigInteger.ONE);
        }

        public static BigFraction of(BigInteger numerator, BigInteger denominator) {
            return new BigFraction(numerator, denominator);
        }

        public boolean isZero() {
            return num.signum() == 0;
        }

        public BigFraction abs() {
            return num.signum() < 0 ? negate() : this;
        }

        public BigFraction negate() {
            return new BigFraction(num.negate(), den);
        }

        public BigFraction add(BigFraction other) {
            return new BigFraction(
                    num.multiply(other.den).add(other.num.multiply(den)),
                    den.multiply(other.den)
            );
        }

        public BigFraction subtract(BigFraction other) {
            return new BigFraction(
                    num.multiply(other.den).subtract(other.num.multiply(den)),
                    den.multiply(other.den)
            );
        }

        public BigFraction multiply(BigFraction other) {
            return new BigFraction(num.multiply(other.num), den.multiply(other.den));
        }

        public BigFraction divide(BigFraction other) {
            if (other.isZero()) {
                throw new ArithmeticException("Division by zero");
            }
            return new BigFraction(num.multiply(other.den), den.multiply(other.num));
        }

        public BigInteger exactBigInteger() {
            if (!den.equals(BigInteger.ONE)) {
                throw new ArithmeticException("Fraction is not an integer: " + this);
            }
            return num;
        }

        @Override
        public int compareTo(BigFraction other) {
            return num.multiply(other.den).compareTo(other.num.multiply(den));
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof BigFraction that)) return false;
            return num.equals(that.num) && den.equals(that.den);
        }

        @Override
        public int hashCode() {
            return Objects.hash(num, den);
        }

        @Override
        public String toString() {
            return den.equals(BigInteger.ONE) ? num.toString() : num + "/" + den;
        }
    }

    public record RrefResult(BigFraction[][] rref, int rank, int[] pivotCols) {}

    /**
     * Reduces augmented matrix [A | b] (size rows x (cols + 1)) to RREF over Q.
     */
    public static RrefResult rref(BigFraction[][] augmented) {
        int rows = augmented.length;
        int totalCols = augmented[0].length;
        int unknowns = totalCols - 1;

        BigFraction[][] m = new BigFraction[rows][totalCols];
        for (int r = 0; r < rows; r++) {
            if (augmented[r].length != totalCols) {
                throw new IllegalArgumentException("Ragged augmented matrix");
            }
            System.arraycopy(augmented[r], 0, m[r], 0, totalCols);
        }

        int[] pivotCols = new int[unknowns];
        java.util.Arrays.fill(pivotCols, -1);

        int pivotRow = 0;
        for (int col = 0; col < unknowns && pivotRow < rows; col++) {
            int bestRow = -1;
            BigFraction bestAbs = BigFraction.ZERO;
            for (int r = pivotRow; r < rows; r++) {
                BigFraction val = m[r][col];
                if (!val.isZero()) {
                    BigFraction absVal = val.abs();
                    if (bestRow == -1 || absVal.compareTo(bestAbs) > 0) {
                        bestRow = r;
                        bestAbs = absVal;
                    }
                }
            }

            if (bestRow == -1) {
                continue;
            }

            if (bestRow != pivotRow) {
                BigFraction[] tmp = m[pivotRow];
                m[pivotRow] = m[bestRow];
                m[bestRow] = tmp;
            }

            BigFraction pivot = m[pivotRow][col];
            for (int c = col; c < totalCols; c++) {
                if (!m[pivotRow][c].isZero()) {
                    m[pivotRow][c] = m[pivotRow][c].divide(pivot);
                }
            }

            for (int r = 0; r < rows; r++) {
                if (r == pivotRow || m[r][col].isZero()) {
                    continue;
                }
                BigFraction factor = m[r][col];
                for (int c = col; c < totalCols; c++) {
                    if (m[pivotRow][c].isZero()) continue;
                    m[r][c] = m[r][c].subtract(factor.multiply(m[pivotRow][c]));
                }
            }

            pivotCols[col] = pivotRow;
            pivotRow++;
        }

        // Consistency check: [0 ... 0 | non-zero]
        for (int r = pivotRow; r < rows; r++) {
            if (!m[r][unknowns].isZero()) {
                throw new IllegalStateException("Inconsistent system at row " + r);
            }
        }

        return new RrefResult(m, pivotRow, pivotCols);
    }

    /**
     * Solves A * x = b when the system has a unique solution.
     */
    public static BigFraction[] solveUnique(BigFraction[][] a, BigFraction[] b) {
        int rows = a.length;
        int cols = a[0].length;
        if (b.length != rows) {
            throw new IllegalArgumentException("Dimension mismatch between A and b");
        }

        BigFraction[][] aug = new BigFraction[rows][cols + 1];
        for (int r = 0; r < rows; r++) {
            System.arraycopy(a[r], 0, aug[r], 0, cols);
            aug[r][cols] = b[r];
        }

        RrefResult res = rref(aug);
        if (res.rank() < cols) {
            throw new IllegalStateException(
                    "System is underdetermined (rank " + res.rank() + " < " + cols + "); use solveVariableIfFixed"
            );
        }

        BigFraction[] x = new BigFraction[cols];
        for (int c = 0; c < cols; c++) {
            int row = res.pivotCols()[c];
            x[c] = res.rref()[row][cols];
        }
        return x;
    }

    /**
     * Useful when Day 7 Part 2 has free variables elsewhere, as long as variable `targetCol`
     * is uniquely determined (no non-zero coefficients in other columns on its pivot row).
     */
    public static BigFraction solveVariableIfFixed(BigFraction[][] a, BigFraction[] b, int targetCol) {
        int rows = a.length;
        int cols = a[0].length;
        BigFraction[][] aug = new BigFraction[rows][cols + 1];
        for (int r = 0; r < rows; r++) {
            System.arraycopy(a[r], 0, aug[r], 0, cols);
            aug[r][cols] = b[r];
        }

        RrefResult res = rref(aug);
        int pivotRow = res.pivotCols()[targetCol];
        if (pivotRow == -1) {
            throw new IllegalStateException("Target column " + targetCol + " is a free variable");
        }

        BigFraction[][] rref = res.rref();
        for (int c = 0; c < cols; c++) {
            if (c != targetCol && !rref[pivotRow][c].isZero()) {
                throw new IllegalStateException(
                        "Target column " + targetCol + " depends on free variable column " + c
                );
            }
        }
        return rref[pivotRow][cols];
    }
}