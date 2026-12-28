package com.dwelguisz.year2025;

import com.dwelguisz.base.AoCDay;
import com.dwelguisz.utilities.Coord2D;

import java.time.Instant;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static com.dwelguisz.utilities.Grid.createCharGridMap;
import static com.dwelguisz.utilities.Grid.getStartingPoint;

public class Laboratories extends AoCDay {
    public void solve() {
        timeMarkers[0] = Instant.now().toEpochMilli();
        List<String> lines = readResoruceFile(2025, 7, false, 0);
        int maxLine = lines.size();
        Map<Coord2D, Character> grid = createCharGridMap(lines);
        Coord2D startingPoint = getStartingPoint(grid, 'S');
        Set<Coord2D> splitters = grid.entrySet().stream().filter(e -> e.getValue() == '^')
                .map(e -> e.getKey()).collect(Collectors.toSet());
        timeMarkers[1] = Instant.now().toEpochMilli();
        part1Answer = solutionPart1(splitters, startingPoint, maxLine);
        timeMarkers[2] = Instant.now().toEpochMilli();
        part2Answer = solutionPart2(splitters, startingPoint, maxLine);
        timeMarkers[3] = Instant.now().toEpochMilli();
        printExplanation = true;
        documentation();
    }

    long solutionPart1(Set<Coord2D> splitters, Coord2D startingPoint, int maxLine) {
        Set<Coord2D> currentRow = new HashSet<>();
        currentRow.add(startingPoint);
        int split = 0;
        for(int i = 1; i < maxLine; i++) {
            Set<Coord2D> nextRow = new HashSet<>();
            for (Coord2D loc : currentRow) {
                if (!splitters.contains(new Coord2D(i, loc.y))) {
                    nextRow.add(new Coord2D(i,loc.y));
                } else {
                    split++;
                    nextRow.add(new Coord2D(i,loc.y - 1));
                    nextRow.add(new Coord2D(i,loc.y + 1));
                }
            }
            currentRow = nextRow;
        }
        return split;
    }

    long solutionPart2(Set<Coord2D> splitters, Coord2D startingPoint, int maxLine) {
        HashMap<Coord2D, Long> counts = new HashMap<>();
        Set<Coord2D> currentRow = new HashSet<>();
        currentRow.add(startingPoint);
        counts.put(startingPoint, 1l);
        for(int i = 1; i < maxLine; i++) {
            Set<Coord2D> nextRow = new HashSet<>();
            for (Coord2D loc : currentRow) {
                if (!splitters.contains(new Coord2D(i,loc.y))) {
                    Coord2D thisLoc = new Coord2D(i,loc.y);
                    nextRow.add(thisLoc);
                    counts.merge(thisLoc, counts.get(loc), (a, b) -> a + b);
                } else {
                    Coord2D thisRow = new Coord2D(i, loc.y-1);
                    counts.merge(thisRow, counts.get(loc), (a, b) -> a + b);
                    thisRow = new Coord2D(i, loc.y+1);
                    counts.merge(thisRow, counts.get(loc), (a, b) -> a + b);
                    nextRow.add(new Coord2D(i, loc.y - 1));
                    nextRow.add(new Coord2D(i, loc.y + 1));
                }
            }
            currentRow = nextRow;
        }

        final int lastRow = maxLine-1;
        return counts.entrySet().stream().filter(k -> k.getKey().x == lastRow)
                .map(e -> e.getValue())
                .reduce(0l, Long::sum);
    }

    void documentation() {
        puzzleName = "Laboratories";
        difficultLevel = "3 out of 10";
        inputDescription = "grid with a starting point (`S`) and splitters (`^`)";
        skills = List.of("Grids", "Sets", "Dynamic programming");
        setup = """
## Parsing
Find the starting point and put the location of each splitter in a set.

## General approach to both parts
A beam starts at `S` and moves down one row at a time. When it hits a splitter, it becomes two beams, one on the left side and one
on the right side. We only need to know the beams in the current row to get the beams in the next row.
""";
        part1Solution = """
For part 1, count how many times a beam is split. The beams in each row are in a set, so two beams that end up in the
same place are only one beam.

```java
                if (!splitters.contains(new Coord2D(i, loc.y))) {
                    nextRow.add(new Coord2D(i,loc.y));
                } else {
                    split++;
                    nextRow.add(new Coord2D(i,loc.y - 1));
                    nextRow.add(new Coord2D(i,loc.y + 1));
                }
```
""";
        part2Solution = """
For part 2, count the number of different paths that a particle can take. There are over 221 trillion paths, so we can't follow each one.

Instead, keep the number of paths that reach each location. When paths come together, add their counts. At a splitter,
the count goes to both the left and the right side.

```java
                    counts.merge(thisLoc, counts.get(loc), (a, b) -> a + b);
```

The answer is the sum of the counts in the last row.
""";
    }
}
