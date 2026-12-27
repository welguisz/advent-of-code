package com.dwelguisz.year2026;

import com.dwelguisz.base.AoCDay;
import com.dwelguisz.utilities.Grid;
import com.google.common.collect.ImmutableMap;

import java.time.Instant;
import java.util.ArrayDeque;
import java.util.List;
import java.util.Map;

public class PeacefulParlor extends AoCDay {
    static final int UP = 1, DOWN = 2, LEFT = 4, RIGHT = 8;
    static final char[] PIECES = {'F', '7', 'J', '|', 'L', '-'};
    static final int[] MASKS = {DOWN|RIGHT, DOWN|LEFT, UP|LEFT, UP|DOWN, UP|RIGHT, LEFT|RIGHT};
    static final int[] MASK_OF = new int[128];
    static { for(int i = 0; i < 6; i++) MASK_OF[PIECES[i]] = MASKS[i];}

    int[] step;
    int[] on;
    int[] off;
    int[] end;
    int edgesOn;
    boolean[] open;
    static final int[] DIRS = {UP, DOWN, LEFT, RIGHT};
    static final int[] OPPOSITE = {DOWN, UP, RIGHT, LEFT};
    int totalCells;

    ArrayDeque<Integer> recheck = new ArrayDeque<>();


    public void solve() {
        timeMarkers[0] = Instant.now().toEpochMilli();
        List<String> lines = readResoruceFile(2026, 9, false, 0);
        char[][] grid = parseLines(lines);
        timeMarkers[1] = Instant.now().toEpochMilli();
        part1Answer = solutionPart1(grid);
        timeMarkers[2] = Instant.now().toEpochMilli();
        part2Answer = solutionPart2(grid);
        timeMarkers[3] = Instant.now().toEpochMilli();
        printExplanation = true;
    }

    char[][] parseLines(List<String> lines) {
        return Grid.createCharGrid(lines);
    }

    boolean[] possiblePieces(char[][] grid, int row, int col) {
        char up = getGrid(grid, row-1, col);
        char down = getGrid(grid, row+1, col);
        char left = getGrid(grid, row, col-1);
        char right = getGrid(grid, row, col+1);
        int must = 0;
        int mustNot = 0;
        if (up != '.') {
            if ((MASK_OF[up] & DOWN) != 0) {
                must |= UP;
            } else {
                mustNot |= UP;
            }
        }
        if (down != '.') {
            if ((MASK_OF[down] & UP) != 0) {
                must |= DOWN;
            } else {
                mustNot |= DOWN;
            }
        }
        if (left != '.') {
            if ((MASK_OF[left] & RIGHT) != 0) {
                must |= LEFT;
            } else {
                mustNot |= LEFT;
            }
        }
        if (right != '.') {
            if ((MASK_OF[right] & LEFT) != 0) {
                must |= RIGHT;
            } else {
                mustNot |= RIGHT;
            }
        }
        boolean[] fits = new boolean[6];
        for (int i = 0; i < MASKS.length; i++) {
            fits[i] = ((MASKS[i] & must) == must) && ((MASKS[i] & mustNot) == 0);
        }
        return fits;
    }

    Long solutionPart1(char[][] grid) {
        boolean placed = true;
        int openSpaces = 0;
        int unknownSpaces = 0;
        for (int i = 0; i < grid.length; i++) {
            for (int j = 0; j < grid[0].length; j++) {
                openSpaces = grid[i][j] != '#' ? openSpaces + 1 : openSpaces;
                unknownSpaces = grid[i][j] == '.' ? unknownSpaces + 1 : unknownSpaces;
            }
        }
        while (placed) {
            placed = false;
            for (int i = 0; i < grid.length; i++) {
                for (int j = 0; j < grid[0].length; j++) {
                    if (getGrid(grid, i, j) != '.') {
                        continue;
                    }
                    boolean fits[] = possiblePieces(grid, i, j);
                    int counts = 0;
                    for (int k = 0; k < fits.length; k++) {
                        counts += fits[k] ? 1 : 0;
                    }
                    if (counts == 1) {
                        for (int k = 0; k < PIECES.length; k++) {
                            if (fits[k]) {
                                grid[i][j] = PIECES[k];
                                placed = true;
                            }
                        }
                    }
                }
            }
        }
        return countKnownItems(grid);
    }

    char getGrid(char[][] grid, int row, int col) {
        if (row < 0 || row >= grid.length || col < 0 || col >= grid[0].length) {
            return '#';
        }
        return grid[row][col];
    }

    Map<Character, Long> pieceCost = new ImmutableMap.Builder<Character, Long>()
            .put('|', 2L)
            .put('-', 3L)
            .put('F', 5L)
            .put('7', 7L)
            .put('L', 11L)
            .put('J', 13L)
            .put('#', 0L)
            .build();

    Long countKnownItems(char[][] grid) {
        Long microseconds = 0L;
        for (int i = 0; i < grid.length; i++) {
            for (int j = 0; j < grid[0].length; j++) {
                Long positionCost = (1L + i + (j * 1000L));
                microseconds += positionCost * pieceCost.getOrDefault(grid[i][j], 0L);
            }
        }
        return microseconds;
    }

    void applyCellRule(int cell) {
        int inAll = 15, inAny = 0;
        for (int mask : MASKS) {
            if ((mask & on[cell]) == on[cell] && (mask & off[cell]) == 0) {
                inAll &= mask;
                inAny |= mask;
            }
        }
        for (int d = 0; d < 4; d++) {
            if ((inAll & DIRS[d]) != 0) {
                turnOn(cell, d);
            }
            else if ((inAny & DIRS[d]) == 0) {
                turnOff(cell, d);
            }
        }
    }

    public void applyNoEarlyLoopRule(int cell) {
        if (edgesOn >= totalCells - 1) return;
        for (int d = 0; d < 4; d++) {
            if (end[cell] == cell + step[d] && ((on[cell] | off[cell]) & DIRS[d]) == 0) {
                turnOff(cell,d);
            }
        }
    }

    public void turnOn(int cell, int d) {
        if ((on[cell] & DIRS[d]) != 0) return;
        int other = cell + step[d];
        on[cell] |= DIRS[d];
        on[other] |= OPPOSITE[d];
        edgesOn++;
        int endA = end[cell];
        int endB = end[other];
        if (endA != other) {
            end[endA] = endB;
            end[endB] = endA;
        }
        recheck.add(cell);
        recheck.add(other);
        recheck.add(endA);
        recheck.add(endB);
    }

    void turnOff(int cell, int d) {
        if ((off[cell] & DIRS[d]) != 0) return;
        int other = cell + step[d];
        off[cell] |= DIRS[d];
        recheck.add(cell);
        if (open[other]) {
            off[other] |= OPPOSITE[d];
            recheck.add(other);
        }
    }

    Long solutionPart2(char[][] grid) {
        int width = grid[0].length + 2;
        int size = (grid.length + 2) * width;
        step = new int[]{-width, width, -1, 1};
        on = new int[size];
        off = new int[size];
        end = new int[size];
        open = new boolean[size];
        totalCells = 0;
        recheck.clear();

        for (int r = 0; r < grid.length; r++) {
            for (int c = 0; c < grid[0].length; c++) {
                int cell = (r + 1) * width + c + 1;
                end[cell] = cell;
                if (grid[r][c] != '#') {
                    open[cell] = true;
                    totalCells++;
                }
            }
        }

        for (int r = 0; r < grid.length; r++) {
            for(int c = 0; c < grid[0].length; c++) {
                int cell = (r + 1) * width + c + 1;
                if (!open[cell]) continue;
                recheck.add(cell);
                for (int d = 0; d < 4; d++) {
                    if (!open[cell + step[d]]) {
                        turnOff(cell, d);
                    } else if (grid[r][c] != '.') {
                        if ((MASK_OF[grid[r][c]] & DIRS[d]) != 0) turnOn(cell, d);
                        else turnOff(cell, d);
                    }
                }
            }
        }

        while (!recheck.isEmpty()) {
            int cell = recheck.poll();
            applyCellRule(cell);
            applyNoEarlyLoopRule(cell);
        }

        if (edgesOn != totalCells) {
            throw new IllegalStateException("Deduction stopped early: " + edgesOn + " of " + totalCells + " edges");
        }

        for (int r = 0; r < grid.length; r++) {
            for (int c = 0; c < grid[0].length; c++) {
                int cell = (r + 1) * width + c + 1;
                for (int i = 0; i < PIECES.length; i++) {
                    if (on[cell] == MASKS[i]) grid[r][c] = PIECES[i];
                }
            }
        }
        return countKnownItems(grid);
    }
}