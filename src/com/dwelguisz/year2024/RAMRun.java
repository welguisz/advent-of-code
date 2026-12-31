package com.dwelguisz.year2024;

import com.dwelguisz.base.AoCDay;
import com.dwelguisz.utilities.Coord2D;
import lombok.Getter;

import java.time.Instant;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class RAMRun extends AoCDay {

    public void solve() {
        timeMarkers[0] = Instant.now().toEpochMilli();
        List<String> lines = readResoruceFile(2024, 18, false, 0);
        List<Coord2D> coords = parseLines(lines);
        timeMarkers[1] = Instant.now().toEpochMilli();
        part1Answer = solutionPart1(new LinkedHashSet<>(coords.subList(0,1024)));
        timeMarkers[2] = Instant.now().toEpochMilli();
        part2Answer = solutionPart2(coords);
        timeMarkers[3] = Instant.now().toEpochMilli();
        printExplanation = true;
        documentation();
    }

    List<Coord2D> parseLines(List<String> lines) {
        Pattern pattern = Pattern.compile("(?<x>\\d+),(?<y>\\d+)");
        List<Coord2D> coords = new ArrayList<>();
        for (String line : lines) {
            Matcher matcher = pattern.matcher(line);
            while (matcher.find()) {
                coords.add(new Coord2D(Integer.parseInt(matcher.group("x")), Integer.parseInt(matcher.group("y"))));
            }
        }
        return coords;
    }
    static int cols = 73;

    int[] delta = {-cols, cols, -1, 1};

    long solutionPart1(Set<Coord2D> badBlocks) {
        int[] state = new int[cols*cols];
        for (int c = 0; c < 73; c++) {
            state[c] = -1;
            state[72*cols+c] = -1;
            state[c*cols] = -1;
            state[c*cols+72] = -1;
        }
        for (Coord2D block : badBlocks) {
            state[(block.x + 1) * cols + (block.y + 1)] = -1;
        }
        int start = cols + 1;
        int end = (71*cols)+71;
        int step = 1;
        state[start] = step;
        Deque<Integer> queue = new ArrayDeque<>();
        queue.add(start);
        while(!queue.isEmpty()) {
            Integer current = queue.poll();
            step = state[current];
            if (current == end) {
                return state[current] - 1;
            }
            for(int d = 0; d < 4; d++) {
                int nextState = current + delta[d];
                if (state[nextState] != 0) continue;
                state[nextState] = step + 1;
                queue.add(nextState);
            }
        }
        return 0L;
    }

    String solutionPart2(List<Coord2D> coords) {
        Integer min = 1024;
        Integer max = coords.size();
        while ((max-min) > 1) {
            int halfWayThere = (min + max) / 2;
            Set<Coord2D> badblocks = new LinkedHashSet<>(coords.subList(0, halfWayThere));
            long turns = solutionPart1(badblocks);
            if (turns != 0L) {
                min = halfWayThere;
            } else {
                max = halfWayThere;
            }
        }
        return coords.get(min).toString();
    }

    void documentation() {
        puzzleName = "RAM Run";
        difficultLevel = "4 out of 10";
        inputDescription = "lines of `x,y` for the location of each falling byte";
        skills = List.of("Breadth first search", "Binary search");
        setup = """
## Parsing
Each line is turned into a `Coord2D`. The order of the lines matters, since it is the order that the bytes fall.
""";
        part1Solution = """
For part 1, find the shortest path from the top left to the bottom right after 1024 bytes have fallen.

### My original solution
Use a priority queue with a class for the state. The bytes were in a list, and every step checked if the next location was in that list.
This took 25 ms.

### What Claude helped with
Claude gave me hints and I wrote the code:

* Every step costs 1, so a normal queue gives the same order as a priority queue.
* One array of integers has everything. A value of -1 is a byte or the border, 0 has not been reached, and anything else is the number of steps.

```java
                if (state[nextState] != 0) continue;
                state[nextState] = step + 1;
                queue.add(nextState);
```

It now runs in about 1 ms.
""";
        part2Solution = """
For part 2, find the first byte that blocks the way to the end.

Once the way is blocked, it stays blocked. This means that a binary search can be used, so it only takes about 12 searches for the 3,450 bytes.

### What Claude helped with
The binary search didn't change, but each search uses the new code from part 1. This went from 58 ms to about 5 ms.
""";
    }
}
