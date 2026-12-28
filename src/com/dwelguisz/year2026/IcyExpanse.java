package com.dwelguisz.year2026;

import com.dwelguisz.base.AoCDay;
import com.dwelguisz.utilities.Coord2D;
import com.google.common.collect.ImmutableMap;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.Value;
import lombok.experimental.NonFinal;

import java.time.Instant;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.stream.Collectors;

public class IcyExpanse extends AoCDay {

    public static List<Coord2D> NEIGHBORS = List.of(new Coord2D(-1,0), new Coord2D(1,0), new Coord2D(0,-1), new Coord2D(0,1));
    public static Map<Character, Coord2D> NEIGHBORS_MOVE = Map.of('D', NEIGHBORS.get(1), 'U', NEIGHBORS.get(0), 'R', NEIGHBORS.get(3), 'L', NEIGHBORS.get(2));

    public static Map<Coord2D, Integer> DIRECTION_HASH = ImmutableMap.of(
            new Coord2D(0, 1), 0,
            new Coord2D(0, -1), 1,
            new Coord2D(1, 0), 2,
            new Coord2D(-1, 0), 3
    );

    @Value
    public static class smallRegionBFS {
        int current;
        Integer steps;
    }

    @Value
    @RequiredArgsConstructor
    public static class smallRegion {
        char[][] grid;
        @NonFinal
        @Setter
        @Getter
        Coord2D startingPoint;
        @NonFinal
        @Setter
        @Getter
        Coord2D endingPoint;
        @NonFinal
        @Setter
        @Getter
        Coord2D currentPoint;
        @NonFinal
        @Setter
        @Getter
        int[][] precomputeMoves;
        @NonFinal
        @Setter
        @Getter
        int cellCount;
        @NonFinal
        @Getter
        @Setter
        Map<Coord2D, Integer> openCells;
        @NonFinal
        @Setter
        @Getter
        int position = 0;
        @NonFinal
        @Setter
        @Getter
        int endPosition = 0;

        public void findImportantSpots() {
            this.startingPoint = findSpot('@');
            this.currentPoint = findSpot('@');
            this.endingPoint = findSpot('S');
        }

        public void precomputeMoves() {
            openCells = new HashMap<>();
            cellCount = 0;
            for(int i = 0; i < grid.length; i++) {
                for (int j = 0; j < grid[0].length; j++) {
                    if (grid[i][j] != '#') {
                        if (grid[i][j] == '@') {
                            position = cellCount;
                        } else if (grid[i][j] == 'S') {
                            endPosition = cellCount;
                        }
                        openCells.put(new Coord2D(i,j), cellCount++);
                    }
                }
            }
            precomputeMoves = new int[4][openCells.size()];
            for(Map.Entry<Coord2D, Integer> cell: openCells.entrySet()) {
                for (Map.Entry<Coord2D, Integer> dir : DIRECTION_HASH.entrySet()) {
                    Coord2D nextSpot = cell.getKey().add(dir.getKey());
                    if (openCells.containsKey(nextSpot)) {
                        precomputeMoves[dir.getValue()][cell.getValue()] = openCells.get(nextSpot);
                    } else {
                        precomputeMoves[dir.getValue()][cell.getValue()] = cell.getValue();
                    }
                }
            }
        }

        public void resetRobot(List<Character> moves) {
            this.currentPoint = this.startingPoint;
            moves.stream().forEach(this::moveRobot);
        }

        public Integer part1Solve() {
            Set<Integer> visited = new HashSet<>();
            PriorityQueue<smallRegionBFS> pq = new PriorityQueue<>(500, (a,b) -> a.steps - b.steps);
            pq.add(new smallRegionBFS(position, 0));
            while (!pq.isEmpty()) {
                smallRegionBFS current = pq.poll();
                if (visited.contains(current.getCurrent())) {
                    continue;
                }
                if (current.getCurrent() == endPosition) {
                    return current.getSteps();
                }
                visited.add(current.getCurrent());
                int[] nextSteps = nextSteps(current.getCurrent());
                for(int step : nextSteps) {
                    if (visited.contains(step)) {
                        continue;
                    }
                    pq.add(new smallRegionBFS(step, current.steps + 1));
                }
            }
            return 0;
        }

        int[] nextSteps(int position) {
            int nextSteps[] = new int[4];
            for (Map.Entry<Coord2D, Integer> step : DIRECTION_HASH.entrySet()) {
                nextSteps[step.getValue()] = precomputeMoves[step.getValue()][position];
            }
            return nextSteps;
        }

        int nextPosition(Coord2D dir) {
            return precomputeMoves[DIRECTION_HASH.get(dir)][position];
        }

        Coord2D findSpot(char mark) {
            for (int i = 0; i < grid.length; i++) {
                for (int j = 0; j < grid[i].length; j++) {
                    if (grid[i][j] == mark) {
                        return new Coord2D(i, j);
                    }
                }
            }
            return null;
        }

        public void moveRobot(char move) {
            Coord2D nextSpot = currentPoint.add(NEIGHBORS_MOVE.get(move));
            if (grid[nextSpot.x][nextSpot.y] != '#') {
                currentPoint = nextSpot;
            }
        }
    }

    @Value
    @RequiredArgsConstructor
    public static class Part2State {
        long positionKey;
        int steps;
        int maxStepsToEnd;
    }

    @Value
    @RequiredArgsConstructor
    public static class IcyExpanseRegion {
        char[][] grid;
        @NonFinal
        @Setter
        List<smallRegion> smallRegions;

        public void createSmallRegions() {
            smallRegions = new ArrayList<>();
            List<Integer> columnSplits = columnSplits();
            for(int x = 0; x < columnSplits.size()-1; x++) {
                int width = (columnSplits.get(x + 1) - columnSplits.get(x)) + 1;
                char[][] newGrid = new char[grid.length][width];
                for (int i = 0; i < grid.length; i++) {
                    for (int j = columnSplits.get(x); j <= columnSplits.get(x + 1); j++) {
                        newGrid[i][j - columnSplits.get(x)] = grid[i][j];
                    }
                }
                smallRegions.add(new smallRegion(newGrid));
            }
            smallRegions.forEach(smallRegion::findImportantSpots);
            smallRegions.forEach(smallRegion::precomputeMoves);
        }

        //In this scenario, all of the robots are independent because # goes all of the way down.
        public Long solutionPart1() {
            return smallRegions.stream().map(smallRegion::part1Solve)
                    .mapToLong(i -> i.longValue())
                    .reduce(0L, Long::sum);
        }

        List<Integer> columnSplits() {
            List<Integer> splits = new ArrayList<>();
            for (int j = 0; j < grid[0].length; j++) {
                boolean split = true;
                for (int i = 0; i < grid.length; i++) {
                    if (grid[i][j] != '#') {
                        split = false;
                    }
                }
                if (split) {
                    splits.add(j);
                }
            }
            return splits;
        }

        public static int[] pairDistances(smallRegion ra, smallRegion rb) {
            int cellsA = ra.cellCount;
            int cellsB = rb.cellCount;
            int n = cellsA * cellsB;

            int[] head = new int[n];
            int[] next = new int[4 * n];
            Arrays.fill(head, -1);
            for(int a = 0; a < cellsA; a++) {
                for(int b = 0; b < cellsB; b++) {
                    for (int m = 0; m < 4; m++) {
                        int edge = 4 * (a * cellsB + b) + m;
                        int to = ra.precomputeMoves[m][a] * cellsB + rb.precomputeMoves[m][b];
                        next[edge] = head[to];
                        head[to] = edge;
                    }
                }
            }

            int[] dist = new int[n];
            Arrays.fill(dist, Integer.MAX_VALUE / 8);
            int[] queue = new int[n];
            int read = 0, write = 0;
            int end = ra.endPosition * cellsB + rb.endPosition;
            dist[end] = 0;
            queue[write++] = end;
            while(read < write) {
                int to = queue[read++];
                for(int edge = head[to]; edge != -1; edge = next[edge]) {
                    int from = edge / 4;
                    if (dist[from] == Integer.MAX_VALUE / 8) {
                        dist[from] = dist[to] + 1;
                        queue[write++] = from;
                    }
                }
            }
            return dist;
        }

        public long createKey(int[] position) {
            long key = 0L;
            int i = 0;
            for (smallRegion smallRegion : smallRegions) {
                key = key * smallRegion.cellCount + position[i];
                i++;
            }
            return key;
        }

        public long endPositionKey() {
            long key = 0L;
            for (smallRegion smallRegion : smallRegions) {
                key = key * smallRegion.cellCount + smallRegion.endPosition;
            }
            return key;
        }

        public int[] unpackKey(long key) {
            int smallRegionCount = smallRegions.size();
            Long tempKey = key;
            int[] unpackPosition = new int[smallRegionCount];
            for (int j = smallRegionCount - 1; j >= 0; j--) {
                unpackPosition[j] = Math.toIntExact(tempKey % smallRegions.get(j).cellCount);
                tempKey = tempKey / smallRegions.get(j).cellCount;
            }
            return unpackPosition;
        }

        public Long solutionPart2() {
            Set<Long> visited = new HashSet<>();
            int[][][] pairDist = new int[smallRegions.size()][smallRegions.size()][];
            for (int i = 0; i < smallRegions.size(); i++) {
                for (int j = i + 1; j < smallRegions.size(); j++) {
                    pairDist[i][j] = pairDistances(smallRegions.get(i), smallRegions.get(j));
                }
            }

            PriorityQueue<Part2State> pq = new PriorityQueue<>(500, (a,b) -> {
                long aScore = a.maxStepsToEnd + a.steps;
                long bScore = b.maxStepsToEnd + b.steps;
                if (aScore < bScore) {
                    return -1;
                } else if (aScore > bScore) {
                    return 1;
                } else {
                    return Long.compare(a.maxStepsToEnd, b.maxStepsToEnd);
                }
            });
            smallRegions.stream().forEach(sr -> sr.resetRobot(new ArrayList<>()));
            int[] currentPosition = new int[smallRegions.size()];
            for (int i = 0; i < smallRegions.size(); i++) {
                currentPosition[i] = smallRegions.get(i).position;
            }
            long currentKey = createKey(currentPosition);
            long endPositionKey = endPositionKey();
            int score = 0;
            for (int i = 0; i < smallRegions.size(); i++) {
                for (int j = i + 1; j < smallRegions.size(); j++) {
                    int cellsB = smallRegions.get(j).cellCount;
                    score = Math.max(score, pairDist[i][j][smallRegions.get(i).position * cellsB + smallRegions.get(j).position]);
                }
            }

            Part2State state = new Part2State(currentKey, 0, score);
            pq.add(state);
            int maxSteps = 0;
            while (!pq.isEmpty()) {
                Part2State current = pq.poll();
                maxSteps = Integer.max(maxSteps, current.getSteps());
                if (current.positionKey == endPositionKey) {
                    return (long) current.getSteps();
                }
                if (visited.contains(current.positionKey)) {
                    continue;
                }
                visited.add(current.positionKey);
                int[] currentPositions = unpackKey(current.positionKey);
                for (int i = 0; i < smallRegions.size(); i++) {
                    smallRegions.get(i).position = currentPositions[i];
                }
                long[] nextPositions = new long[4];
                int[] nextScore = new int[4];

                for (Coord2D dir : DIRECTION_HASH.keySet()) {
                    int dirInt = DIRECTION_HASH.get(dir);
                    int[] nextSRPosition = new int[smallRegions.size()];
                    nextScore[dirInt] = Integer.MIN_VALUE;

                    for (int i = 0; i < smallRegions.size(); i++) {
                        nextSRPosition[i] = smallRegions.get(i).nextPosition(dir);
                        for (int j = i + 1; j < smallRegions.size(); j++) {
                            int cellsB = smallRegions.get(j).cellCount;
                            nextScore[dirInt] = Math.max(nextScore[dirInt], pairDist[i][j][smallRegions.get(i).nextPosition(dir) * cellsB + smallRegions.get(j).nextPosition(dir)]);
                        }
                    }
                    nextPositions[DIRECTION_HASH.get(dir)] = createKey(nextSRPosition);
                }
                for(int i = 0; i < nextPositions.length; i++) {
                    if (visited.contains(nextPositions[i])) {
                        continue;
                    }
                    Part2State nextState = new Part2State(nextPositions[i], current.steps + 1, nextScore[i]);
                    pq.add(nextState);
                }
            }
            return 0L;
        }

    }

    public void solve() {
        timeMarkers[0] = Instant.now().toEpochMilli();
        List<String> lines = readResoruceFile(2026, 10, false, 0);
        List<IcyExpanseRegion> regions = parseLines(lines);
        timeMarkers[1] = Instant.now().toEpochMilli();
        part1Answer = solutionPart1(regions);
        timeMarkers[2] = Instant.now().toEpochMilli();
        part2Answer = solutionPart2(regions);
        timeMarkers[3] = Instant.now().toEpochMilli();
        printExplanation = true;
        documentation();
    }

    List<IcyExpanseRegion> parseLines(List<String> lines) {
        List<IcyExpanseRegion> regions = new ArrayList<>();
        List<List<Character>> charLines = new ArrayList<>();
        for (String line : lines) {
            if (line.trim().isEmpty()) {
                regions.add(new IcyExpanseRegion(createRegion(charLines)));
                charLines = new ArrayList<>();
            } else {
                charLines.add(line.chars().mapToObj(c -> (char) c).collect(Collectors.toList()));
            }
        }
        regions.add(new IcyExpanseRegion(createRegion(charLines)));
        regions.forEach(IcyExpanseRegion::createSmallRegions);
        return regions;
    }

    public static char[][] createRegion(List<List<Character>> charLines) {
        int height = charLines.size();
        int width = charLines.get(0).size();
        char[][] region = new char[height][width];
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                region[i][j] = charLines.get(i).get(j);
            }
        }
        return region;
    }
    Long solutionPart1(List<IcyExpanseRegion> regions) {
        return regions.stream().map(IcyExpanseRegion::solutionPart1).reduce(1L, (a, b) -> a * b);
    }

    Long solutionPart2(List<IcyExpanseRegion> regions) {
        return regions.stream().map(IcyExpanseRegion::solutionPart2).reduce(1L, (a, b) -> a * b);
    }

    void documentation() {
        puzzleName = "Icy Expanse";
        difficultLevel = "6 out of 10";
        inputDescription = "mazes with robots (`@`), shelters (`S`) and walls (`#`), separated by blank lines";
        skills = List.of("Breadth First Search", "A*", "Heuristics", "Mixed radix numbers");
        setup = """
## Parsing
The input has several regions. In each region, there are columns that are walls from top to bottom, so a region can be
split into smaller mazes that each have one robot and one shelter.

## General approach to both parts
Find the number of steps for each region and multiply them together.
""";
        part1Solution = """
For part 1, the robots are independent. Find the shortest path for each robot and add them together to get
the number for the region.
""";
        part2Solution = """
For part 2, every robot gets the same moves, and they all have to be in their shelters at the same time. If a robot
would hit a wall, it stays where it is.

### My original solution
I used A* where the state is the location of every robot. To guess how far there is to go, I did a reverse BFS from each
shelter to get the distance from every cell. The robot that is the furthest away gives the least number of steps that are left.

This took 750 ms and looked at about 230,000 states.

### What Claude helped with
The reverse BFS was the right idea, but the guess was too low. It treats each robot as if it can move on its own, and the hard part is
that moving one robot home can push another one away. Claude suggested two changes:

* **Make each state cheap.** Number the open cells and work out ahead of time where each move goes. All of the locations are then
  packed into one `long`. It works like a number where each robot is a digit, and the base is the number of cells in its
  maze. This took part 2 down to 231 ms.

```java
                key = key * smallRegion.cellCount + position[i];
```

* **Do the reverse BFS on pairs of robots.** For every pair, find the least number of shared moves that gets both of them home. The
  largest value over all of the pairs is a much better guess and is still never too high. Only about 3,100 states are needed now.

There were two things to watch out for:

* Use the maximum and not the sum. One move can help several robots, so a sum can be too high, and then A* can
  return a path that is not the shortest.
* A robot that hits a wall stays where it is, so the reverse BFS has to be built from the forward moves.

It now runs in about 90 ms.
""";
    }
}
