package com.dwelguisz.year2026;

import com.dwelguisz.base.AoCDay;
import com.dwelguisz.utilities.Coord2D;
import com.dwelguisz.utilities.Coord3D;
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
        List<Coord2D> values = parseLines(lines);
        timeMarkers[1] = Instant.now().toEpochMilli();
        part1Answer = solutionPart1(values);
        timeMarkers[2] = Instant.now().toEpochMilli();
        part2Answer = solutionPart2(values);
        timeMarkers[3] = Instant.now().toEpochMilli();
        printExplanation = true;
    }

    public List<Coord2D> parseLines(List<String> lines) {
        List<Coord2D> values = new ArrayList<>();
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

    public Integer solutionPart1(List<Coord2D> values) {
        Set<Set<Coord2D>> squares = new HashSet<>();
        Integer maxSide = Math.max(maxX, maxY);
        Integer maxDistance = 2 * maxSide;
        for (final Coord2D c : values) {
            for (int i = 1; i < maxDistance; i++) {
                final Integer requiredManhattanDistance = i;
                List<Coord2D> treesMDaway = values.stream()
                        .filter(t -> c.manhattanDistance(t).equals(requiredManhattanDistance))
                        .collect(Collectors.toList());
                //there are two trees that are MD away. We need to see if there is another tree from both trees that
                //the same Manhattan Distance from each other. If so, this is the fourth corner
                if (!treesMDaway.isEmpty()) {
                    final Coord2D possibleTreeDownX = c.add(new Coord2D(0, requiredManhattanDistance));
                    final Coord2D possibleTreeDownY = c.add(new Coord2D(requiredManhattanDistance, 0));
                    final Coord2D possibleTreeDiagnoal = c.add(new Coord2D(requiredManhattanDistance, requiredManhattanDistance));
                    if (values.contains(possibleTreeDiagnoal) && values.contains(possibleTreeDownX) &&
                            values.contains(possibleTreeDownY)) {
                        squares.add(ImmutableSet.of(c, possibleTreeDownX, possibleTreeDownY, possibleTreeDiagnoal));
                    }
                }
            }
        }
        return squares.size();
    }

    public Integer solutionPart2(List<Coord2D> values) {
        Set<Set<Coord2D>> squares = new HashSet<>();
        Integer maxSide = Math.max(maxX, maxY);
        Integer maxDistance = 2 * maxSide;
        for (final Coord2D c : values) {
            for (int i = 1; i < maxDistance; i++) {
                final Integer requiredManhattanDistance = i;
                List<Coord2D> treesMDaway = values.stream()
                        .filter(t -> c.manhattanDistance(t).equals(requiredManhattanDistance))
                        .collect(Collectors.toList());
                //there are two trees that are MD away. We need to see if there is another tree from both trees that
                //the same Manhattan Distance from each other. If so, this is the fourth corner
                if (!treesMDaway.isEmpty()) {
                    final Coord2D possibleTreeDownX = c.add(new Coord2D(0, requiredManhattanDistance));
                    final Coord2D possibleTreeDownY = c.add(new Coord2D(requiredManhattanDistance, 0));
                    final Coord2D possibleTreeDiagnoal = c.add(new Coord2D(requiredManhattanDistance, requiredManhattanDistance));
                    if (values.contains(possibleTreeDiagnoal) && values.contains(possibleTreeDownX) &&
                            values.contains(possibleTreeDownY)) {
                        squares.add(ImmutableSet.of(c, possibleTreeDownX, possibleTreeDownY, possibleTreeDiagnoal));
                    }
                    treesMDaway.remove(possibleTreeDownX);
                    treesMDaway.remove(possibleTreeDownY);
                    for (Coord2D possibleDiagnoal : treesMDaway) {
                        Coord2D diff = possibleDiagnoal.add(c.multiply(-1));

                        Coord2D possible1 = c.add(new Coord2D(diff.y * -1, diff.x));
                        if (values.contains(possible1)) {
                            Coord2D possibleDiagnnoalSquared = possible1.add(diff);
                            if (values.contains(possibleDiagnnoalSquared)) {
                                squares.add(ImmutableSet.of(c, possible1, possibleDiagnoal, possibleDiagnnoalSquared));
                            }
                        }
                    }
                }
            }
        }
        return squares.size();
    }
}
