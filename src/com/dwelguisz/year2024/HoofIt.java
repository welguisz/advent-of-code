package com.dwelguisz.year2024;

import com.dwelguisz.base.AoCDay;
import com.dwelguisz.utilities.Coord2D;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

import static com.dwelguisz.utilities.Grid.createIntegerGridMap;
import static com.dwelguisz.utilities.Grid.getStartingPoints;

public class HoofIt extends AoCDay {

    List<Coord2D> nextLocs = List.of(
            new Coord2D(-1,0),
            new Coord2D(1,0),
            new Coord2D(0, -1),
            new Coord2D(0, 1)
    );

    public void solve() {
        timeMarkers[0] = Instant.now().toEpochMilli();
        List<String> lines = readResoruceFile(2024, 10, false, 0);
        Map<Coord2D, Integer> grid = createIntegerGridMap(lines);
        List<Coord2D> startingPoints = getStartingPoints(grid, 0);
        timeMarkers[1] = Instant.now().toEpochMilli();
        part1Answer = solutionPart1(grid, startingPoints);
        timeMarkers[2] = Instant.now().toEpochMilli();
        part2Answer = solutionPart2(grid, startingPoints);
        timeMarkers[3] = Instant.now().toEpochMilli();
        printExplanation = true;
        documentation();
    }

    long solutionPart1(Map<Coord2D, Integer> grid, List<Coord2D> startingPoints) {
        long ans = 0;
        for (Coord2D startingPoint : startingPoints) {
            ans += findPath(grid, startingPoint);
        }
        return ans;
    }

    long solutionPart2(Map<Coord2D, Integer> grid, List<Coord2D> startingPoints) {
        long ans = 0;
        for (Coord2D startingPoint : startingPoints) {
            ans += findRatingsPath(grid, startingPoint);
        }
        return ans;
    }

    long findPath(
            Map<Coord2D, Integer> grid,
            Coord2D startingPoint
    ) {
        Queue<Coord2D> states = new LinkedList<>();
        states.add(startingPoint);
        Set<Coord2D> foundEndPoints = new HashSet<>();
        while (!states.isEmpty()) {
            Coord2D currentPoint = states.poll();
            Integer currentlevel = grid.get(currentPoint);
            List<Coord2D> tmp = nextLocs.stream()
                    .map(nextLoc -> nextLoc.add(currentPoint))
                    .filter(loc -> grid.getOrDefault(loc, -1000) == currentlevel+1)
                    .toList();
            if (currentlevel == 8) {
                foundEndPoints.addAll(tmp.stream()
                        .filter(loc -> grid.getOrDefault(loc, -1000) == 9)
                        .collect(Collectors.toSet()));
            } else  {
                states.addAll(tmp);
            }
        }
        return foundEndPoints.size();
    }

    long findRatingsPath(
            Map<Coord2D, Integer> grid,
            Coord2D startingLocation
    ) {
        Queue<Coord2D> states = new LinkedList<>();
        states.add(startingLocation);
        List<Coord2D> endPoints = new ArrayList<>();
        while (!states.isEmpty()) {
            Coord2D currentPoint = states.poll();
            Integer currentlevel = grid.get(currentPoint);
            List<Coord2D> tmp = nextLocs.stream()
                    .map(nextLoc -> nextLoc.add(currentPoint))
                    .filter(loc -> grid.getOrDefault(loc, -1000) == currentlevel+1)
                    .toList();
            if (currentlevel == 8) {
                endPoints.addAll(tmp.stream()
                        .filter(loc -> grid.getOrDefault(loc, -1000) == 9)
                        .toList());
            } else {
                states.addAll(tmp);
            }
        }
        return endPoints.size();
    }

    void documentation() {
        puzzleName = "Hoof It";
        difficultLevel = "2 out of 10";
        inputDescription = "grid of digits, where each digit is a height";
        skills = List.of("Grids", "Breadth first search");
        setup = """
## Parsing
Turn the lines into a map of integers and find all of the places with a height of 0.

## General approach to both parts
Start from each 0 and move to neighbors that are exactly 1 higher until getting to a 9. The height always goes up,
so a path can never go back to a place where it has already been.
""";
        part1Solution = """
For part 1, count how many different 9s can be reached from each 0. The end points are in a set, so each one is only counted once.
""";
        part2Solution = """
For part 2, count the number of different paths. This is the same search, but the end points are in a list, so
a 9 is counted once for every path that gets there.
""";
    }
}