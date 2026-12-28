package com.dwelguisz.year2025;

import com.dwelguisz.base.AoCDay;
import com.dwelguisz.utilities.Coord2D;
import com.dwelguisz.utilities.Grid;

import java.time.Instant;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static com.dwelguisz.utilities.Grid.createCharGridMap;

public class PrintingDepartment extends AoCDay {
    public void solve() {
        timeMarkers[0] = Instant.now().toEpochMilli();
        List<String> lines = readResoruceFile(2025, 4, false, 0);
        int[][] neighbors = parseLines(lines);
        timeMarkers[1] = Instant.now().toEpochMilli();
        part1Answer = solutionPart1(neighbors);
        timeMarkers[2] = Instant.now().toEpochMilli();
        part2Answer = solutionPart2(neighbors);
        timeMarkers[3] = Instant.now().toEpochMilli();
        printExplanation = true;
        documentation();
    }

    int[][] parseLines(List<String> lines) {
        int[][] neighbors = new int[lines.size()][lines.get(0).length()];
        for (int r = 0; r < lines.size(); r++) {
            Arrays.fill(neighbors[r], 0);
        }
        char[][] grid = Grid.createCharGrid(lines);
        for (int r = 0; r < grid.length; r++) {
            for (int c = 0; c < grid[0].length; c++) {
                if (grid[r][c] != '@') {
                    neighbors[r][c] = 1000;
                }
                for (int i = r - 1; i <= r+1; i++) {
                    for (int j = c - 1; j <= c + 1; j++) {
                        if (r == i && c == j) continue;
                        if (i < 0 || i >= grid.length || j < 0 || j >= grid[0].length) continue;
                        if (grid[i][j] == '@') neighbors[r][c]++;
                    }
                }
            }
        }
        return neighbors;
    }

    public long solutionPart1(int[][] neighbors) {
        long answer = 0;
        for (int r = 0; r < neighbors.length; r++) {
            for (int c = 0; c < neighbors[0].length; c++) {
                if (neighbors[r][c] < 4) answer++;
            }
        }
        return answer;
    }

    public long solutionPart2(int[][] neighbors) {
        ArrayDeque<int[]> toRemove = new ArrayDeque<>();
        for (int r = 0; r < neighbors.length; r++) {
            for (int c = 0; c < neighbors[0].length; c++) {
                if (neighbors[r][c] < 4) toRemove.add(new int[]{r, c});
            }
        }
        long answer = 0L;
        while(!toRemove.isEmpty()) {
            int[] roll = toRemove.poll();
            answer++;
            for(int r = roll[0] - 1; r <= roll[0] + 1; r++) {
                for (int c= roll[1] - 1; c <= roll[1] + 1; c++) {
                    if (r == roll[0] && c == roll[1]) continue;
                    if (r < 0 || r >= neighbors.length || c < 0 || c >= neighbors[0].length) continue;
                    if (--neighbors[r][c] == 3) toRemove.add(new int[]{r, c});
                }
            }
        }
        return answer;
    }

    void documentation() {
        puzzleName = "Printing Department";
        difficultLevel = "3 out of 10";
        inputDescription = "grid with rolls of paper (`@`) and empty spaces (`.`)";
        skills = List.of("Grids", "Neighbor counting", "Queue");
        setup = """
## Parsing
Turn the lines into a grid and count the rolls in the 8 spaces around each roll. Empty spaces start at 1000 so that they are
never counted as a roll that can be removed.

## General approach to both parts
A roll can be removed if there are fewer than 4 rolls around it.
""";
        part1Solution = """
For part 1, count the rolls that can be removed.

### My original solution
Keep a set of `Coord2D` for the rolls. For each roll, build its 8 neighbors with a stream and count the ones that are in the set.
This took 17 ms.

### What Claude helped with
Claude suggested storing the number of neighbors for each roll. The counting is done while parsing, so part 1 only has to
count the values that are less than 4. It now takes about 1 ms.
""";
        part2Solution = """
For part 2, removing a roll can make other rolls removable. Keep going until no more rolls can be removed and count them.

### My original solution
Check every roll, remove the ones that have fewer than 4 neighbors and then check every roll again. Stop when nothing was removed.
This took 166 ms.

### What Claude helped with
Removing a roll only changes the 8 spaces around it, so there is no need to check every roll again. Put the removable rolls
in a queue. When a roll is removed, subtract 1 from each of its neighbors.

```java
                    if (--neighbors[r][c] == 3) toRemove.add(new int[]{r, c});
```

A roll is only added when its count goes from 4 to 3. That happens once, so a roll is never added twice.

It now runs in about 5 ms.
""";
    }
}
