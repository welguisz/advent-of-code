package com.dwelguisz.year2026;

import com.dwelguisz.base.RationalLinearSolver;
import com.dwelguisz.base.RationalLinearSolver.BigFraction;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Day07SolverHelper {

    public record LinearEquation(Map<String, Long> terms, long rhs) {
        public static LinearEquation anchor(String var, long value) {
            return new LinearEquation(Map.of(var, 1L), value);
        }

        public static LinearEquation offset(String target, String base, long delta) {
            // target - base = delta
            if (target.equals(base)) {
                return new LinearEquation(Map.of(), delta);
            }
            return new LinearEquation(Map.of(target, 1L, base, -1L), delta);
        }

        public static LinearEquation midpoint(String mid, String a, String b) {
            // 2*mid - a - b = 0
            Map<String, Long> terms = new HashMap<>();
            terms.merge(mid, 2L, Long::sum);
            terms.merge(a, -1L, Long::sum);
            terms.merge(b, -1L, Long::sum);
            terms.values().removeIf(v -> v == 0L);
            return new LinearEquation(terms, 0L);
        }
    }

    public static BigFraction solveForVariable(List<LinearEquation> equations, String targetVar) {
        Map<String, Integer> varToCol = new HashMap<>();
        for (LinearEquation eq : equations) {
            for (String var : eq.terms().keySet()) {
                varToCol.computeIfAbsent(var, k -> varToCol.size());
            }
        }

        Integer targetCol = varToCol.get(targetVar);
        if (targetCol == null) {
            throw new IllegalArgumentException("Target variable not present in equations: " + targetVar);
        }

        int rows = equations.size();
        int cols = varToCol.size();
        BigFraction[][] a = new BigFraction[rows][cols];
        BigFraction[] b = new BigFraction[rows];

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                a[r][c] = BigFraction.ZERO;
            }
            LinearEquation eq = equations.get(r);
            for (Map.Entry<String, Long> entry : eq.terms().entrySet()) {
                int c = varToCol.get(entry.getKey());
                a[r][c] = BigFraction.of(entry.getValue());
            }
            b[r] = BigFraction.of(eq.rhs());
        }

        return RationalLinearSolver.solveVariableIfFixed(a, b, targetCol);
    }

    // Example wiring inside your Day 7 Part 2 method
    public static long[] solveXAndY(List<String> inputLines, String targetLabel) {
        List<LinearEquation> xEquations = new ArrayList<>();
        List<LinearEquation> yEquations = new ArrayList<>();

        for (String line : inputLines) {
            // Replace with your existing Day 7 parser cases:
            //   case anchor(label, x0, y0):
            //       xEquations.add(LinearEquation.anchor(label, x0));
            //       yEquations.add(LinearEquation.anchor(label, y0));
            //   case offset(target, base, dx, dy):
            //       xEquations.add(LinearEquation.offset(target, base, dx));
            //       yEquations.add(LinearEquation.offset(target, base, dy));
            //   case midpoint(mid, a, b):
            //       xEquations.add(LinearEquation.midpoint(mid, a, b));
            //       yEquations.add(LinearEquation.midpoint(mid, a, b));
        }

        BigFraction xVal = solveForVariable(xEquations, targetLabel);
        BigFraction yVal = solveForVariable(yEquations, targetLabel);

        return new long[]{
                xVal.exactBigInteger().longValueExact(),
                yVal.exactBigInteger().longValueExact()
        };
    }
}