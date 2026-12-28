package com.dwelguisz.year2025;

import com.dwelguisz.base.AoCDay;
import com.dwelguisz.utilities.Coord2D;
import com.dwelguisz.utilities.Coord3D;
import com.dwelguisz.utilities.UnionFind;
import org.apache.commons.lang3.tuple.Pair;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.stream.Collectors;


public class Playground extends AoCDay {
    List<Coord3D> points;

    static int CONNECTIONS = 1000;
    long distance(int i, int j) {
        Coord3D a = points.get(i);
        Coord3D b = points.get(j);
        long dx = a.x - b.x;
        long dy = a.y - b.y;
        long dz = a.z - b.z;
        return dx*dx + dy*dy + dz*dz;
    }

    int find(int[] parent, int p) {
        while (parent[p] != p) {
            parent[p] = parent[parent[p]];
            p = parent[p];
        }
        return p;
    }

    public void solve() {
        timeMarkers[0] = Instant.now().toEpochMilli();
        List<String> lines = readResoruceFile(2025, 8, false, 0);
        parseLines(lines);
        timeMarkers[1] = Instant.now().toEpochMilli();
        part1Answer = solutionPart1();
        timeMarkers[2] = Instant.now().toEpochMilli();
        part2Answer = solutionPart2();
        timeMarkers[3] = Instant.now().toEpochMilli();
        printExplanation = true;
        documentation();
    }

    void parseLines(List<String> lines) {
        points = new ArrayList<>();
        for (String line : lines) {
            String[] splits = line.split(",");
            points.add(new Coord3D(Integer.parseInt(splits[0]), Integer.parseInt(splits[1]), Integer.parseInt(splits[2])));
        }
    }

    Long solutionPart1() {
        int n = points.size();
        PriorityQueue<Long> shortest = new PriorityQueue<>(Comparator.reverseOrder());
        long limit = Long.MAX_VALUE;
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                long edge = distance(i, j) * n * n + i * n + j;
                if (edge >= limit) continue;
                shortest.add(edge);
                if (shortest.size() > CONNECTIONS) shortest.poll();
                if (shortest.size() == CONNECTIONS) limit = shortest.peek();
            }
        }
        int[] parent = new int[n];
        for (int i = 0; i < n; i++) parent[i] = i;
        for (long edge : shortest) {
            int pair = (int) (edge % ((long) n * n));
            parent[find(parent, pair / n)] = find(parent, pair % n);
        }
        int sizes[] = new int[n];
        for (int i = 0; i < n; i++) sizes[find(parent, i)]++;
        Arrays.sort(sizes);
        return (long) sizes[n-1] * sizes[n-2] * sizes[n-3];
    }

    long solutionPart2() {
        int n = points.size();
        long[] best = new long[n];
        int[] from = new int[n];
        boolean[] joined = new boolean[n];
        Arrays.fill(best, Long.MAX_VALUE);
        best[0] = 0;
        long longest = -1;
        long answer = 0;
        for (int step = 0; step < n; step++) {
            int next = -1;
            for (int i = 0; i < n; i++) {
                if (!joined[i] && (next == -1 || best[i] < best[next])) next = i;
            }
            joined[next] = true;
            if (step > 0 && best[next] > longest) {
                longest = best[next];
                answer = (long) points.get(next).x * points.get(from[next]).x;
            }
            for (int i = 0;  i < n; i++) {
                if (joined[i]) continue;
                long d = distance(next, i);
                if (d < best[i]) {
                    best[i] = d;
                    from[i] = next;
                }
            }
        }
        return answer;
    }

    void documentation() {
        puzzleName = "Playground";
        difficultLevel = "5 out of 10";
        inputDescription = "lines of `x,y,z` for the location of each junction box";
        skills = List.of("Union-find", "Priority queue", "Prim's algorithm");
        setup = """
## Parsing
Each line is turned into a `Coord3D`.

## General approach to both parts
Junction boxes are connected in order of distance, starting with the closest pair. Boxes that are connected are in the same circuit.
There is no need for the square root, since the squared distances are in the same order.
""";
        part1Solution = """
For part 1, make the 1000 shortest connections and multiply the sizes of the three largest circuits.

### My original solution
Make a list of every pair of boxes, sort it by distance and join the first 1000 pairs with union-find. With 1000 boxes, there are
about 500,000 pairs. Making and sorting them took 187 ms, which was counted as parsing time.

### What Claude helped with
The order of the 1000 connections doesn't matter, so the full list doesn't need to be sorted. Claude suggested keeping only
the 1000 shortest in a priority queue, with the longest one on top. When there are more than 1000, remove the top one.

The distance and both boxes are packed into one `long`, so no objects are needed for the pairs. The distance is the
highest part, so comparing two of these numbers compares the distances first.

```java
                long edge = distance(i, j) * n * n + i * n + j;
```

Union-find also uses box numbers in an array instead of a map of `Coord3D`. Parsing now takes about 3 ms and part 1 about 13 ms.
""";
        part2Solution = """
For part 2, keep connecting until all of the boxes are in one circuit. The answer is the product of the `x` values for the last connection.

### My original solution
Keep joining pairs from the sorted list until the size of the circuit is the number of boxes. This took 2 ms,
but it needed the sorted list from the parsing step.

### What Claude helped with
Claude suggested Prim's algorithm, which doesn't need the list. Start with one box and always add the closest box that is not in the circuit yet.
The longest connection that is used is the same one that would join everything together at the end.

```java
            if (step > 0 && best[next] > longest) {
                longest = best[next];
                answer = (long) points.get(next).x * points.get(from[next]).x;
            }
```

The `(long)` also fixes a possible problem in my original solution. It multiplied two `int` values, which could overflow with a different input.

Part 2 now takes about 13 ms. The total for the day went from 194 ms to 29 ms.
""";
    }
}
