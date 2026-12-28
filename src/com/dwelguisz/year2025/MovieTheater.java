package com.dwelguisz.year2025;

import com.dwelguisz.base.AoCDay;
import com.dwelguisz.utilities.Coord2D;
import org.apache.commons.lang3.tuple.Pair;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static java.lang.Math.abs;
import static java.lang.Math.max;
import static java.lang.Math.min;

public class MovieTheater extends AoCDay {
    public void solve() {
        timeMarkers[0] = Instant.now().toEpochMilli();
        List<String> lines = readResoruceFile(2025, 9, false, 0);

        List<Coord2D> red_tiles = parseLines(lines);
        timeMarkers[1] = Instant.now().toEpochMilli();
        part1Answer = solutionPart1(red_tiles);
        timeMarkers[2] = Instant.now().toEpochMilli();
        part2Answer = solutionPart2(red_tiles);
        timeMarkers[3] = Instant.now().toEpochMilli();
        printExplanation = true;
        documentation();
    }

    static long area(Coord2D a, Coord2D b) {
        return (long) (abs(a.x - b.x) + 1) * (abs(a.y - b.y) + 1);
    }

    public List<Coord2D> parseLines(List<String> lines) {
        return lines.stream().map(s -> s.split(","))
                .map(sA -> new Coord2D(Integer.parseInt(sA[0]), Integer.parseInt(sA[1])))
                .collect(Collectors.toList());
    }

    public long solutionPart1(List<Coord2D> tiles) {
        long best = 0L;
        for (int i = 0; i < tiles.size(); i++) {
            for (int j = i+1; j < tiles.size(); j++) {
                Coord2D a = tiles.get(i);
                Coord2D b = tiles.get(j);
                best = Math.max(best, area(a,b));
            }
        }
        return best;
    }

    public long solutionPart2(List<Coord2D> tiles) {
        long best = 0L;
        for (int i = 0; i < tiles.size(); i++) {
            for (int j = i+1; j < tiles.size(); j++) {
                Coord2D a = tiles.get(i);
                Coord2D b = tiles.get(j);
                long area = area(a, b);
                if (area <= best) continue;
                Coord2D topLeft = new Coord2D(min(a.x, b.x), min(a.y, b.y));
                Coord2D bottomRight = new Coord2D(max(a.x, b.x), max(a.y, b.y));
                if (rectangleInPolygon(topLeft, bottomRight, tiles)) {
                    best = area;
                }
            }
       }
        return best;
    }

    boolean rectangleInPolygon(Coord2D topLeft, Coord2D bottomRight, List<Coord2D> points) {
        int size = points.size();
        for (int i = 0; i < size; i++) {
            Coord2D p = points.get(i);
            Coord2D q = points.get((i + 1) % size);
            if (max(p.x, q.x) > topLeft.x && min(p.x, q.x) < bottomRight.x && max(p.y, q.y) > topLeft.y && min(p.y, q.y) < bottomRight.y) {
                return false;
            }
        }
        Coord2D center = topLeft.add(bottomRight);
        boolean inside = false;
        for (int i = 0; i < size; i++) {
            Coord2D p = points.get(i);
            Coord2D q = points.get((i + 1) % size);
            if (p.x == q.x && 2 * p.x > center.x && (2 * p.y > center.y) != (2* q.y > center.y)) {
                inside = !inside;
            }
        }
        return inside;
    }

    void documentation() {
        puzzleName = "Movie Theater";
        difficultLevel = "6 out of 10";
        inputDescription = "lines of `x,y` for the location of each red tile";
        skills = List.of("Geometry", "Point in polygon", "Ray casting");
        setup = """
## Parsing
Each line is turned into a `Coord2D`.

## General approach to both parts
Choose two red tiles to be the opposite corners of a rectangle and find the largest area. The tiles in the corners are
included, so 1 is added to each side.

```java
        return (long) (abs(a.x - b.x) + 1) * (abs(a.y - b.y) + 1);
```
""";
        part1Solution = """
For part 1, any two red tiles can be used, so check every pair.

### My original solution
Make a list of every pair and then go through the list to find the largest area. This took 21 ms.

### What Claude helped with
Calculate the area inside of the loop, so the list of pairs isn't needed. It now takes about 7 ms.
""";
        part2Solution = """
For part 2, the red tiles are connected in order to make a loop. The rectangle has to stay inside of the loop.

### My original solution
For every pair, check that the corners are inside of the polygon and that the sides of the rectangle don't cross the sides
of the polygon. Then calculate the area. This took 343 ms.

### What Claude helped with
Claude suggested two changes:

* **Check the area first.** If the area is not larger than the best one so far, skip the pair. Most pairs never need the polygon check.
* **Use a simpler check.** All of the sides are horizontal or vertical. The rectangle is inside of the loop if no side of the
  loop goes through the inside of the rectangle and the center of the rectangle is inside of the loop.

```java
            if (area <= best) continue;
```

The center is found with ray casting. Everything is doubled, so the center doesn't need a fraction.

Claude also found a hidden bug in my original check. It could accept a rectangle that covers a U-shaped notch in the loop. It didn't change
the answer for my input, but it could be wrong for other shapes.

It now runs in about 44 ms.
""";
    }
}
