package com.dwelguisz.year2024;

import com.dwelguisz.base.AoCDay;
import com.dwelguisz.utilities.Coord2D;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import org.apache.commons.lang3.tuple.Pair;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static com.dwelguisz.utilities.Grid.createCharGrid;
import static com.dwelguisz.utilities.Grid.createCharGridMap;

public class RaceCondition extends AoCDay {
    char[][] grid;
    int cols;
    int rows;
    int start;
    int end;
    int openSpaces;
    int[] steps; //index is (row * cols + col)
    int[] delta;
    int[] orderNumbers;
    public void solve() {
        timeMarkers[0] = Instant.now().toEpochMilli();
        List<String> lines = readResoruceFile(2024, 20, false, 0);
        parseLines(lines);
        timeMarkers[1] = Instant.now().toEpochMilli();
        part1Answer = bothSolutions(2);
        timeMarkers[2] = Instant.now().toEpochMilli();
        part2Answer = bothSolutions( 20);
        timeMarkers[3] = Instant.now().toEpochMilli();
        printExplanation = true;
        documentation();
    }

    void parseLines(List<String> lines) {
        String rowBuffer = String.valueOf('#').repeat(40+lines.get(0).length());
        String colBuffer = String.valueOf('#').repeat(20);
        List<String> tmpLines = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            tmpLines.add(rowBuffer);
        }
        for (String l : lines) {
            tmpLines.add(colBuffer + l + colBuffer);
        }
        for (int i = 0; i < 20; i++) {
            tmpLines.add(rowBuffer);
        }
        grid = createCharGrid(tmpLines);
        rows = grid.length;
        cols = grid[0].length;
        delta = new int[]{-cols, cols, -1, 1};
        steps = new int[rows * cols];
        openSpaces = 0;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (grid[r][c] != '#') {
                    openSpaces++;
                }
            }
        }
        orderNumbers = new int[openSpaces];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (grid[r][c] == 'S') {
                    start = r * cols + c;
                }
                if (grid[r][c] == 'E') {
                    end = r * cols + c;
                }
            }
        }
        Set<Integer> visited = new HashSet<>();
        int current = end;
        int step = 1;
        int order = openSpaces;
        steps[current] = step;
        while (current != start) {
            int nextStep = 0;
            visited.add(current);
            for (int i = 0; i < 4; i++) {
                nextStep = current + delta[i];
                int nextRow = nextStep / cols;
                int nextCol = nextStep % cols;
                if (steps[nextStep] == 0 && grid[nextRow][nextCol] != '#') break;
            }
            step++;
            steps[nextStep] = step;
            orderNumbers[--order] = current;
            current = nextStep;
        }
        orderNumbers[0] = start;
    }

    List<Pair<Integer, Integer>> possibleCheats(List<Coord2D> path, int jump) {
        int length = path.size();
        List<Pair<Integer, Integer>> checks = new ArrayList<>();
        for (int i = 0; i < length; i++) {
            for (int j = i+102; j < length; j++) {
                Integer md = path.get(j).manhattanDistance(path.get(i));
                if (md <= jump) {
                    checks.add(Pair.of(j-i,md));
                }
            }
        }
        return checks;
    }

    long bothSolutions(final int jump) {
        long possibleCheats = 0L;
        int negativeJump = jump * -1;
        for (int orderSpace = 0; orderSpace < orderNumbers.length; orderSpace++) {
            int state = orderNumbers[orderSpace];
            int row = state / cols;
            int col = state % cols;
            for (int deltaRow = negativeJump; deltaRow <= jump; deltaRow++) {
                for (int deltaCol = negativeJump; deltaCol <= jump; deltaCol++) {
                    int manhattanDistance = Math.abs(deltaCol) + Math.abs(deltaRow);
                    if(manhattanDistance > jump || manhattanDistance == 0) continue;
                    int cheatRow = row + deltaRow;
                    int cheatCol = col + deltaCol;
                    int cheatState = cheatRow * cols + cheatCol;
                    if (steps[cheatState] == 0) continue;
                    int cheatSave = steps[state] - steps[cheatState] - manhattanDistance;
                    if (cheatSave >= 100) possibleCheats++;
                }
            }
        }
        return possibleCheats;
    }

    void documentation() {
        puzzleName = "Race Condition";
        difficultLevel = "5 out of 10";
        inputDescription = "maze with a start (`S`), an end (`E`) and walls (`#`)";
        skills = List.of("Grids", "Manhattan distance");
        setup = """
## Parsing
There is only one path from `S` to `E` and it has no dead ends. Start at `E` and walk to `S`, saving the number of steps to the end for each cell.

`E` is set to 1 instead of 0. This way, a 0 is always a wall. There is also a border of 20 walls around the grid, so a cheat can never go outside of it.

## General approach to both parts
A cheat is a jump from one place on the path to another one. The time saved is the difference in the steps to the end, minus the time for the jump:

```java
                    int cheatSave = steps[state] - steps[cheatState] - manhattanDistance;
                    if (cheatSave >= 100) possibleCheats++;
```

### My original solution
Find the path with a priority queue, where each state had a copy of the path. Then compare every place on the path with every later
place, and make a list of the ones that are close enough. This took 61 ms to parse, 192 ms for part 1 and 184 ms for part 2.

### What Claude helped with
Claude's hints were that there is only one way to go from each cell, and that the locations can be stored as numbers.

From there, I came up with a different plan. With the steps to the end for each cell, only the cells around each place need to be checked,
instead of the rest of the path. Claude checked the plan and pointed out that the time for the jump also has to be subtracted.
""";
        part1Solution = """
For part 1, a jump can be up to 2 steps. This went from 192 ms to about 5 ms.
""";
        part2Solution = """
For part 2, a jump can be up to 20 steps, which is at most 840 cells around each place. This uses the same method as part 1 and went from 184 ms to about 35 ms.
""";
    }
}
