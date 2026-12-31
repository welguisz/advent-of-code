package com.dwelguisz.year2024;

import com.dwelguisz.base.AoCDay;
import com.dwelguisz.utilities.Grid;

import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.List;
import java.util.PriorityQueue;

public class ReindeerMaze extends AoCDay {

    //For these int arrays, index 0 is for UP. 1 is FOR RIGHT; 2 is FOR DOWN; 3 is FOR LEFT.
    //Turning is +1 or +3 (mod 4)
    static final int[] DR = {-1, 0, 1, 0};
    static final int[] DC = {0, 1, 0, -1};
    char[][] grid;
    int cols;
    int start;
    int end;
    int[] scores;

    public void solve() {
        timeMarkers[0] = Instant.now().toEpochMilli();
        List<String> lines = readResoruceFile(2024, 16, false, 0);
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
        grid = Grid.createCharGrid(lines);
        cols = grid[0].length;
        for (int r = 0; r < grid.length; r++) {
            for (int c = 0; c < cols; c++) {
                if (grid[r][c] == 'S') start = r * cols + c;
                if (grid[r][c] == 'E') end = r * cols + c;
            }
        }
    }

    int move(int state, int step) {
        int cell = state / 4;
        int dir = state % 4;
        int r = cell / cols + step * DR[dir];
        int c = cell % cols + step * DC[dir];
        return grid[r][c] == '#' ? -1 : (r * cols + c) * 4 + dir;
    }

    long solutionPart1() {
        int states = grid.length * cols * 4;
        scores = new int[states];
        Arrays.fill(scores, Integer.MAX_VALUE);
        PriorityQueue<Long> queue = new PriorityQueue<>();
        visit(queue, start * 4 + 1, 0);
        while (!queue.isEmpty()) {
            long key = queue.poll();
            int state = (int) (key % states);
            int score = (int) (key / states);
            if (score > scores[state]) continue;
            if (state / 4 == end) return score;
            int cell = state / 4;
            int dir = state % 4;
            visit(queue, move(state, 1), score + 1);
            visit(queue, cell * 4 + (dir + 1) % 4, score + 1000);
            visit(queue, cell * 4 + (dir + 3) % 4, score + 1000);
        }
        return 0L;
    }

    void visit(PriorityQueue<Long> queue, int state, int score) {
        if (state == -1 || score >= scores[state]) return;
        scores[state] = score;
        queue.add((long) score * scores.length + state);
    }

    long solutionPart2() {
        int best = Integer.MAX_VALUE;
        for (int dir = 0; dir < 4; dir++) best = Math.min(best, scores[end*4+dir]);
        boolean[] seen = new boolean[scores.length];
        ArrayDeque<Integer> queue = new ArrayDeque<>();
        for (int dir = 0; dir < 4; dir++) goBack(queue, seen, end * 4 + dir, best);
        boolean[] seats = new boolean[scores.length / 4];
        long answer = 0L;
        while (!queue.isEmpty()) {
            int state = queue.poll();
            int cell = state / 4;
            int dir = state % 4;
            if (!seats[cell]) {
                seats[cell] = true;
                answer++;
            }
            goBack(queue, seen, move(state, -1), scores[state] - 1);
            goBack(queue, seen, cell * 4 + (dir + 1) % 4, scores[state] - 1000);
            goBack(queue, seen, cell * 4 + (dir + 3) % 4, scores[state] - 1000);
        }
        return  answer;
    }

    void goBack(ArrayDeque<Integer> queue, boolean[] seen, int state, int score) {
        if (state == -1 || seen[state] || scores[state] != score) return;
        seen[state] = true;
        queue.add(state);
    }

    void documentation() {
        puzzleName = "Reindeer Maze";
        difficultLevel = "6 out of 10";
        inputDescription = "maze with a start (`S`), an end (`E`) and walls (`#`)";
        skills = List.of("Dijkstra's algorithm", "Packing state into a long", "Working backward");
        setup = """
## Parsing
Turn the lines into a grid and find the start and the end.

## General approach to both parts
A step costs 1 and a turn costs 1000, so the direction matters. The location and direction are packed into one number:
`(row * cols + col) * 4 + direction`.
""";
        part1Solution = """
For part 1, find the lowest score to get from the start to the end.

### My original solution
Use Dijkstra's algorithm with a class for the state. Each state had a copy of the full path that was used to get there. This took 124 ms.

### What Claude helped with
Claude suggested keeping only the best score for each state in an array. The queue has `score * states + state`
in one `long`, so the lowest score still comes out first and no objects are needed for the states.

```java
        queue.add((long) score * scores.length + state);
```

It now runs in about 12 ms.
""";
        part2Solution = """
For part 2, count the cells that are on at least one of the best paths.

### My original solution
Search again, but keep going to find all of the best paths. Every state had its own copy of the path, so this took 2122 ms.

### What Claude helped with
The scores from part 1 have everything that is needed. Claude suggested starting at the end and walking backward. The state before it is on a best path
only if its score is lower by exactly the cost of the move, which is 1 for a step and 1000 for a turn.

```java
            goBack(queue, seen, move(state, -1), scores[state] - 1);
            goBack(queue, seen, cell * 4 + (dir + 1) % 4, scores[state] - 1000);
            goBack(queue, seen, cell * 4 + (dir + 3) % 4, scores[state] - 1000);
```

A cell can be on the best paths in more than one direction, so the cells are counted instead of the states. It now runs in about 1 ms.
""";
    }
}
