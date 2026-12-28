package com.dwelguisz.year2026;

import com.dwelguisz.base.AoCDay;
import com.dwelguisz.utilities.Coord2D;
import com.google.common.collect.ImmutableSet;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class FoggyForest extends AoCDay {
    int maxX = Integer.MIN_VALUE;
    int maxY = Integer.MIN_VALUE;

    public void solve() {
        timeMarkers[0] = Instant.now().toEpochMilli();
        List<String> lines = readResoruceFile(2026, 3, false, 0);
        Set<Coord2D> values = parseLines(lines);
        timeMarkers[1] = Instant.now().toEpochMilli();
        part1Answer = solutionPart1(values);
        timeMarkers[2] = Instant.now().toEpochMilli();
        part2Answer = solutionPart2(values);
        timeMarkers[3] = Instant.now().toEpochMilli();
        printExplanation = true;
        documentation();
    }

    public Set<Coord2D> parseLines(List<String> lines) {
        Set<Coord2D> values = new HashSet<>();
        int y = 0;
        for (String line : lines) {
            int x = 0;
            for (Character c : line.toCharArray()) {
                if (c.equals('#')) {
                    values.add(new Coord2D(y, x));
                }
                x++;
            }
            maxX = Math.max(maxX, x);
            y++;
        }
        maxY = Math.max(maxY, y);
        return values;
    }

    public Integer solutionPart1(Set<Coord2D> values) {
        Integer squares = 0;
        for (final Coord2D a : values) {
            for (final Coord2D b : values) {
                if (a.equals(b)) {
                    continue;
                }
                Integer deltaX = a.x - b.x;
                Integer deltaY = a.y - b.y;
                if ((deltaX < 0) || (deltaY <= 0)) {
                    continue;
                }
                if ((deltaX != 0) && (deltaY != 0)) {
                    continue;
                }
                Coord2D corner3 = new Coord2D(a.x - deltaY, a.y + deltaX);
                Coord2D corner4 = new Coord2D(b.x - deltaY, b.y + deltaX);
                if (values.contains(corner3) && values.contains(corner4)) {
                    squares++;
                }
            }
        }
        return squares;
    }

    public Integer solutionPart2(Set<Coord2D> values) {
        Integer squares = 0;
        for (final Coord2D a : values) {
            for (final Coord2D b : values) {
                Integer deltaX = a.x - b.x;
                Integer deltaY = a.y - b.y;
                if ((deltaX < 0) || (deltaY <= 0)) {
                    continue;
                }
                Coord2D corner3 = new Coord2D(a.x - deltaY, a.y + deltaX);
                Coord2D corner4 = new Coord2D(b.x - deltaY, b.y + deltaX);
                if (values.contains(corner3) && values.contains(corner4)) {
                    squares++;
                }
            }
        }
        return squares;
    }

    void documentation() {
        puzzleName = "Foggy Forest";
        difficultLevel = "2 out of 10";
        inputDescription = "grid where `#` is a tree";
        skills = List.of("Geometry", "Coordinates", "Set", "Rotation");
        setup = """
## Parsing
Go through the grid and save the coordinates of every `#`. My input has 1,492 trees.

## General approach to both parts
Count the squares that have a tree on all four corners. Part 1 only counts squares that line up
with the grid. Part 2 also counts the tilted ones.
""";
        part1Solution = """
### My original solution
For every tree, I went through every possible Manhattan distance and streamed the whole list of trees to find
the ones at that distance. If there were any, I checked if the other three corners of the square were trees.
The squares were saved as a `Set<Set<Coord2D>>` so that each one was only counted once.

```java
            for (int i = 1; i < maxDistance; i++) {
                final Integer requiredManhattanDistance = i;
                List<Coord2D> treesMDaway = values.stream()
                        .filter(t -> c.manhattanDistance(t).equals(requiredManhattanDistance))
                        .collect(Collectors.toList());
```

This gave the right answer, but it took 1902 ms. It worked out to about 620 million distance checks.

### What Claude helped with
Claude pointed out that the distance loop is not needed. Any two trees make an edge, and turning that edge
90 degrees tells us exactly where the other two corners have to be. So now it is a loop over pairs of trees
and two lookups.

```java
                Coord2D corner3 = new Coord2D(a.x - deltaY, a.y + deltaX);
                Coord2D corner4 = new Coord2D(b.x - deltaY, b.y + deltaX);
                if (values.contains(corner3) && values.contains(corner4)) {
                    squares++;
                }
```

For part 1, skip the pair unless one of the deltas is 0. It now runs in about 50 ms.
""";
        part2Solution = """
### My original solution
Part 2 was the part 1 code plus another loop over the trees at each distance to look for the tilted squares.
The trees were in a `List`, so every `contains` had to scan the list. It took 5605 ms.

### What Claude helped with
Part 2 is the same loop over pairs without the check for a delta of 0. Two other changes made the difference:

* **Use a `Set` for the trees.** Each `contains` is now a hash lookup instead of a scan.
* **Count each square once.** Going around a square, each edge is a quarter turn from the last one, so exactly
  one of the four edges passes the check below. That means a counter is enough and the `Set` of squares can go away.

```java
                if ((deltaX < 0) || (deltaY <= 0)) {
                    continue;
                }
```

Only one side of that check can include 0. I first had `<= 0` on both sides, which skipped every square that
lines up with the grid. My answer was too low by exactly my part 1 answer. It now runs in about 75 ms.
""";
    }
}
