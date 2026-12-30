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

}
