package com.dwelguisz.year2024;

import com.dwelguisz.base.AoCDay;
import com.dwelguisz.utilities.Coord2D;
import com.dwelguisz.utilities.Grid;
import org.apache.commons.lang3.tuple.Pair;

import java.time.Instant;
import java.util.*;

import static com.dwelguisz.utilities.Grid.createCharGridMap;
import static com.dwelguisz.utilities.Grid.getStartingPoint;
import static com.dwelguisz.utilities.Grid.DIRECTIONS;

public class GuardGallivant extends AoCDay {
    char[][] grid;
    int states;
    int start;
    int cols;
    int rows;
    List<Integer> path;
    int currentGuard;

    // 0 -> guard is ^. 1 -> guard is >.  2 -> guard is v. 3 -> guard is <
    static final char[] guardPosition = {'^', '>', 'v', '<'};
    static final int[] DELTA_ROW = {-1, 0, 1, 0};
    static final int[] DELTA_COL = {0, 1, 0, -1};

    int[] lastGuard;

    public void solve() {
        timeMarkers[0] = Instant.now().toEpochMilli();
        List<String> lines = readResoruceFile(2024, 6, false, 0);
        parseLines(lines);
        timeMarkers[1] = Instant.now().toEpochMilli();
        part1Answer = solutionPart1(start, true);
        timeMarkers[2] = Instant.now().toEpochMilli();
        part2Answer = solutionPart2();
        timeMarkers[3] = Instant.now().toEpochMilli();
        printExplanation = true;
        documentation();
    }

    void parseLines(List<String> lines) {
        cols = lines.get(0).length() + 2;
        rows = lines.size() + 2;
        List<String> newLines = new ArrayList<>();
        char[] horizontalBorder = new char[cols];
        Arrays.fill(horizontalBorder, '@');
        newLines.add(new String(horizontalBorder));
        for (String l : lines) {
            newLines.add('@' + l + '@');
        }
        newLines.add(new String(horizontalBorder));
        grid = Grid.createCharGrid(newLines);
        states = grid.length * grid[0].length;
        path = new ArrayList<>();
        lastGuard = new int[states * 4];
        currentGuard = 1;
        for (int r = 0; r < grid.length; r++) {
            for (int c = 0; c < grid[0].length; c++) {
                for (int p = 0; p < 4; p++) {
                    if (grid[r][c] == guardPosition[p]) {
                        start = (r * cols + c) * 4 + p;
                        return;
                    }
                }
            }
        }
    }

    long solutionPart1(int start, boolean part1) {
        int current = start;
        int state = current / 4;
        int dir = current % 4;
        int row = state / cols;
        int col = state % cols;
        boolean[] cellVisited = new boolean[states];
        List<Integer> thisPath = new ArrayList<>();
        while (grid[row][col] != '@') {
            if (part1) {
                thisPath.add((row * cols + col) * 4 + dir);
            }
            cellVisited[state] = true;
            if (lastGuard[current] == currentGuard) {
                return -1L;
            }
            lastGuard[current] = currentGuard;
            int nextRow = row + DELTA_ROW[dir];
            int nextCol = col + DELTA_COL[dir];
            if (grid[nextRow][nextCol] == '#') {
                dir = (dir + 1) % 4;
            } else {
                row = nextRow;
                col = nextCol;
            }
            state = (row * cols) + col;
            current = (state * 4) + dir;
        }
        if (!part1) {
            return 1;
        }
        long answer = 0L;
        for (int i = 0; i < cellVisited.length; i++) {
            if (cellVisited[i]) {
                answer++;
            }
        }
        if (part1) {
            path = new ArrayList<>(thisPath);
        }
        return answer;
    }

    long solutionPart2() {
        long createLoop = 0L;
        Set<Integer> alreadyVisited = new HashSet<>();
        alreadyVisited.add(start/4);
        for (int i = 0; i < path.size()-1; i++) {
            currentGuard++;
            int current = path.get(i);
            int nextStop = path.get(i+1);
            int obstacle = nextStop / 4;
            if (alreadyVisited.contains(obstacle)) continue;
            alreadyVisited.add(obstacle);
            int obstacleRow = obstacle / cols;
            int obstacleCol = obstacle % cols;
            grid[obstacleRow][obstacleCol] = '#';
            if (solutionPart1(current, false) == -1L) {
                createLoop++;
            }
            grid[obstacleRow][obstacleCol] = '.';
        }
        return createLoop;
    }

    void documentation() {
        puzzleName = "Guard Gallivant";
        difficultLevel = "6 out of 10";
        inputDescription = "grid with a guard (`^`), obstacles (`#`) and empty spaces (`.`)";
        skills = List.of("Grids", "Simulation", "Packing state into an int", "Loop detection");
        setup = """
## Parsing
Turn the lines into a grid and put a border of `@` around it. When the guard gets to the border, the guard has left the grid.

## General approach to both parts
The guard walks straight and turns right at an obstacle. The row, column and direction are packed into one number:

```java
                        start = (r * cols + c) * 4 + p;
```
""";
        part1Solution = """
For part 1, count the cells that the guard visits before leaving the grid. The path is also saved in order for part 2.
""";
        part2Solution = """
For part 2, count the places where one new obstacle makes the guard walk in a loop. Only the cells on the guard's path
need to be checked, since an obstacle anywhere else would never be hit.

### My original solution
Put an obstacle on each cell of the path, and start walking from the spot right before it. If the guard is in the same place
with the same direction again, it is a loop. The grid was a map of `Coord2D`, and the places were kept in sets of pairs.
This took 586 ms.

### What Claude helped with
Claude gave me hints and I wrote the code:

* **Use numbers and arrays.** A place with a direction is one number, so there are no objects to create and no hashing.
* **Don't repeat work that only part 1 needs.** Part 2 doesn't need the path or the number of cells.
* **Use one array for all of the walks.** Instead of true or false, `lastGuard` stores the number of the last walk that was there.
  Each walk has a new number, so the array never has to be cleared.

```java
            if (lastGuard[current] == currentGuard) {
                return -1L;
            }
            lastGuard[current] = currentGuard;
```

Claude also found a hidden bug in my original solution. An obstacle can't be put where the guard starts, but my code could do that if the path
crossed the start again. It didn't change the answer for my input. The fix is to add the starting cell to `alreadyVisited` before the loop.

It now runs in 30 to 45 ms.
""";
    }
}
