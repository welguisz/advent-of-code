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
}
