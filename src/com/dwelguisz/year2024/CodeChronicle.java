package com.dwelguisz.year2024;

import com.dwelguisz.base.AoCDay;
import com.dwelguisz.utilities.Coord2D;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.dwelguisz.utilities.Grid.createCharGrid;
import static com.dwelguisz.utilities.Grid.createCharGridMap;

public class CodeChronicle extends AoCDay {

    long[] keys;
    long[] locks;

    int keyCount;
    int lockCount;

    public void solve() {
        timeMarkers[0] = Instant.now().toEpochMilli();
        List<String> lines = readResoruceFile(2024, 25, false, 0);
        parseLines(lines);
        timeMarkers[1] = Instant.now().toEpochMilli();
        part1Answer = solutionPart1();
        timeMarkers[2] = Instant.now().toEpochMilli();
        part2Answer = solutionPart2();
        timeMarkers[3] = Instant.now().toEpochMilli();
        printExplanation = true;
        documentation();
    }

    boolean isLock(String topRow) {
        return topRow.equals("#####");
    }

    void addToLists(List<String> temp) {
        char[][] grid = createCharGrid(temp);
        long value = 0;
        for (int r = 1; r < grid.length - 1; r++) {
            for (int c = 0; c < grid[0].length; c++) {
                value <<= 1;
                value += (grid[r][c] == '#') ? 1 : 0;
            }
        }
        if (isLock(temp.get(0))) {
            locks[lockCount] = value;
            lockCount++;
        } else {
            keys[keyCount] = value;
            keyCount++;
        }
    }

    void parseLines(List<String> lines) {
        int itemCount = Math.toIntExact(lines.stream().filter(String::isEmpty).count());
        keys = new long[itemCount];
        locks = new long[itemCount];
        keyCount = 0;
        lockCount = 0;

        List<String> temp = new ArrayList<>();
        for (String line : lines) {
            if (line.isEmpty()) {
                addToLists(temp);
                temp.clear();
            } else {
                temp.add(line);
            }
        }
        addToLists(temp);
    }

    boolean keyFits(long key, long lock) {
        long andResult = key & lock;
        return andResult == 0l;
    }

    long solutionPart1() {
        long answer = 0L;
        for (int i = 0; i < keyCount; i++) {
            for (int j = 0; j < lockCount; j++) {
                if(keyFits(keys[i], locks[j])) {
                    answer++;
                }
            }
        }
        return answer;
    }

    String solutionPart2() {
        return "Press link to complete.";
    }

    void documentation() {
        puzzleName = "Code Chronicle";
        difficultLevel = "2 out of 10";
        inputDescription = "groups of 7 lines, where each group is a key or a lock";
        skills = List.of("Bitmasks");
        setup = """
## Parsing
If the first row of a group is `#####`, then it is a lock. If not, it is a key.

Each key and lock is packed into a `long`, where each bit is a cell. The first and last rows are skipped, since they can never overlap. This leaves 25 bits.
""";
        part1Solution = """
For part 1, count the pairs of keys and locks that fit together without any overlap.

### My original solution
Each key and lock was a map of `Coord2D`, and every cell was compared. There are 250 keys and 250 locks, so this was done 62,500 times and took 90 ms.

### What Claude helped with
I had the idea of packing information into a `long`, and Claude's hint was that all of the cells in a key or a lock fit in one.
An `&` finds the cells that are in both. If the result is 0, the key fits.

```java
        long andResult = key & lock;
        return andResult == 0l;
```

My first try used XNOR, which doesn't work, because it also gives a 1 when both of the bits are 0. It now runs in about 2 ms.
""";
        part2Solution = """
There is no puzzle to solve for part 2. It is unlocked by getting all of the other stars for the year.
""";
    }
}
