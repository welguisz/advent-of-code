package com.dwelguisz.year2025;

import com.dwelguisz.base.AoCDay;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.dwelguisz.utilities.Grid.createCharGrid;

public class TrashCompactor extends AoCDay {

    public void solve() {
        timeMarkers[0] = Instant.now().toEpochMilli();
        List<String> lines = readResoruceFile(2025, 6, false, 0);
        char[][] grid = createCharGrid(lines);
        timeMarkers[1] = Instant.now().toEpochMilli();
        part1Answer = solutionPart1(grid);
        timeMarkers[2] = Instant.now().toEpochMilli();
        part2Answer = solutionPart2(grid);
        timeMarkers[3] = Instant.now().toEpochMilli();
        printExplanation = true;
        documentation();
    }

    List<Character> OPERANDS = List.of('+', '*');

    long solutionPart1(char[][] grid) {
        Map<Integer, List<Long>> values = new HashMap<>();
        List<Character> operations = new ArrayList<>();
        for (int y = 0; y < grid.length; y++) {
            int counter = 0;
            boolean isOperand = OPERANDS.contains(grid[y][0]);
            int value = 0;
            for(int x = 0; x < grid[0].length; x++) {
                if (isOperand) {
                    if (OPERANDS.contains(grid[y][x])) {
                        operations.add(grid[y][x]);
                    }
                } else {
                    if (grid[y][x] == ' ') {
                        if (value != 0) {
                            values.computeIfAbsent(counter, k -> new ArrayList<>()).add((long) value);
                            value = 0;
                            counter++;
                        }
                    } else if (x == grid[0].length - 1) {
                        value *= 10;
                        value += grid[y][x] - 48;
                        values.computeIfAbsent(counter, k -> new ArrayList<>()).add((long) value);
                        value = 0;
                        counter++;
                    } else {
                        value *= 10;
                        value += grid[y][x] - 48;
                    }
                }
            }
        }
        long answer = 0l;
        for (int i = 0; i < operations.size(); i++) {
            if (operations.get(i) == '+') {
                answer += values.get(i).stream().reduce(0L, Long::sum);
            } else if (operations.get(i) == '*') {
                answer += values.get(i).stream().reduce(1L, (a,b) -> a*b);
            }
        }
        return answer;
    }

    List<Character> BREAK_CHARS = List.of('-', '+', ' ');
    long solutionPart2(char[][] grid) {
        Map<Integer, List<Long>> values = new HashMap<>();
        List<Character> operations = new ArrayList<>();
        int decOperationSize = 0;
        for (int x = 0; x < grid[0].length; x++) {
            int value = 0;
            int operationsSize = operations.size();
            for (int y = 0; y < grid.length; y++) {
                boolean incCounter = true;
                for(int y1 = 0; y1 < grid.length; y1++) {
                    if (!BREAK_CHARS.contains(grid[y1][x])) {
                        incCounter = false;
                        break;
                    }
                }
                if (incCounter) {
                    decOperationSize = 0;
                }
                boolean isOperand = OPERANDS.contains(grid[y][0]);
                if (isOperand) {
                    if (value != 0) {
                        values.computeIfAbsent(operationsSize - decOperationSize, k -> new ArrayList<>()).add((long) value);
                        value = 0;
                    }
                    if (OPERANDS.contains(grid[y][x])) {
                        operations.add(grid[y][x]);
                        decOperationSize = 1;
                    }
                } else {
                    if (grid[y][x] == ' ') {
                        if (value != 0) {
                            values.computeIfAbsent(operationsSize - decOperationSize, k -> new ArrayList<>()).add((long) value);
                            value = 0;
                        }
                    } else if (BREAK_CHARS.contains(grid[y][x])) {
                        values.computeIfAbsent(operationsSize - decOperationSize , k -> new ArrayList<>()).add((long) value);
                        value = 0;
                    } else {
                        value *= 10;
                        value += grid[y][x] - 48;
                    }
                }
            }
        }
        long answer = 0l;
        for (int i = 0; i < operations.size(); i++) {
            if (i == 1000) {
                System.out.println("Break here");
            }
            List<Long> tmp = values.get(i);
            if (operations.get(i) == '+') {
                answer += values.get(i).stream().reduce(0L, Long::sum);
            } else if (operations.get(i) == '*') {
                answer += values.get(i).stream().reduce(1L, (a,b) -> a*b);
            }
        }
        return answer;
    }

    void documentation() {
        puzzleName = "Trash Compactor";
        difficultLevel = "3 out of 10";
        inputDescription = "math problems written side by side in columns, with the operators (`+` or `*`) on the last line";
        skills = List.of("Text parsing", "Grids");
        setup = """
## Parsing
Turn the lines into a grid of characters. The spaces have to be kept, since part 2 depends on the column of each digit.

## General approach to both parts
Each problem is a group of numbers with one operator under it. Collect the numbers for each problem in a map, using
the number of the problem as the key. Then add or multiply the numbers and sum all of the results.
""";
        part1Solution = """
For part 1, the numbers are read normally, from left to right. Go through each row and build the numbers one digit at a time.
A space ends the number, and the next number in that row belongs to the next problem.
""";
        part2Solution = """
For part 2, the numbers are read from top to bottom, so each column is a number. Go through the grid by column instead of by row.

* The operator is under the first column of each problem, so finding an operator starts a new problem.
* A column with only spaces separates two problems.

The puzzle reads the columns from right to left. We can go from left to right, since the order doesn't matter
when adding or multiplying.
""";
    }
}
