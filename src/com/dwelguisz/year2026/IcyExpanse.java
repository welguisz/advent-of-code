package com.dwelguisz.year2026;

import com.dwelguisz.base.AoCDay;
import com.dwelguisz.utilities.Coord2D;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.Value;
import lombok.experimental.NonFinal;

import java.time.Instant;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.stream.Collectors;

public class AoC2026Day10 extends AoCDay {

    public static List<Coord2D> NEIGHBORS = List.of(new Coord2D(-1,0), new Coord2D(1,0), new Coord2D(0,-1), new Coord2D(0,1));
    public static Map<Character, Coord2D> NEIGHBORS_MOVE = Map.of('D', NEIGHBORS.get(1), 'U', NEIGHBORS.get(0), 'R', NEIGHBORS.get(3), 'L', NEIGHBORS.get(2));
    @Value
    public static class smallRegionBFS {
        Coord2D current;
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
        int[][] distanceToShelter;

        public void findImportantSpots() {
            this.startingPoint = findSpot('@');
            this.currentPoint = findSpot('@');
            this.endingPoint = findSpot('S');
        }

        public void reverseBFS() {
            distanceToShelter = new int[grid.length][grid[0].length];
            for (int[] row : distanceToShelter) {
                Arrays.fill(row, Integer.MAX_VALUE/8);
            }
            if (endingPoint == null) {
                return;
            }
            ArrayDeque<smallRegionBFS> queue = new ArrayDeque<>(500);
            smallRegionBFS start = new smallRegionBFS(endingPoint, 0);
            queue.add(start);
            Set<Coord2D> visited = new HashSet<>();
            while (!queue.isEmpty()) {
                smallRegionBFS current = queue.poll();
                if(visited.contains(current.getCurrent())) {
                    continue;
                }
                visited.add(current.getCurrent());
                Coord2D point = current.getCurrent();
                distanceToShelter[point.x][point.y] = current.steps;
                List<Coord2D> nextSteps = nextSteps(current.getCurrent());
                for(Coord2D step : nextSteps) {
                    queue.add(new smallRegionBFS(step, current.steps + 1));
                }
            }
        }

        public void resetRobot(List<Character> moves) {
            this.currentPoint = this.startingPoint;
            moves.stream().forEach(this::moveRobot);
        }

        public Integer part1Solve() {
            Set<Coord2D> visited = new HashSet<>();
            PriorityQueue<smallRegionBFS> pq = new PriorityQueue<>(500, (a,b) -> a.steps - b.steps);
            pq.add(new smallRegionBFS(startingPoint, 0));
            while (!pq.isEmpty()) {
                smallRegionBFS current = pq.poll();
                if (visited.contains(current.getCurrent())) {
                    continue;
                }
                if (current.getCurrent().equals(endingPoint)) {
                    return current.getSteps();
                }
                visited.add(current.getCurrent());
                List<Coord2D> nextSteps = nextSteps(current.getCurrent());
                for(Coord2D step : nextSteps) {
                    pq.add(new smallRegionBFS(step, current.steps + 1));
                }
            }
            return 0;
        }

        List<Coord2D> nextSteps(Coord2D current) {
            return NEIGHBORS.stream().map(n -> current.add(n))
                    .filter(n -> grid[n.x][n.y] != '#')
                    .collect(Collectors.toList());
        }

        Map<Character, Coord2D> part2Steps() {
            Map<Character, Coord2D> nextSteps = new HashMap<>();
            for(Map.Entry<Character, Coord2D> entry : NEIGHBORS_MOVE.entrySet()) {
                Coord2D nextStep = entry.getValue().add(currentPoint);
                if (grid[nextStep.x][nextStep.y] != '#') {
                    nextSteps.put(entry.getKey(), nextStep);
                } else {
                    nextSteps.put(entry.getKey(), currentPoint);
                }
            }
            return nextSteps;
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

        public boolean inShelter() {
            return currentPoint.equals(endingPoint);
        }

        public int manhattanDistanceToShelter() {
            return currentPoint.manhattanDistance(endingPoint);
        }
    }

    @Value
    @RequiredArgsConstructor
    public static class Part2State {
        List<Coord2D> currentLocations;
        List<Coord2D> endingLocations;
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
                int width = (columnSplits.get(x+1) - columnSplits.get(x))+1;
                char[][] newGrid = new char[grid.length][width];
                for(int i = 0; i < grid.length; i++) {
                    for (int j = columnSplits.get(x); j <= columnSplits.get(x+1); j++) {
                        newGrid[i][j- columnSplits.get(x)] = grid[i][j];
                    }
                }
                smallRegions.add(new smallRegion(newGrid));
                smallRegions.forEach(smallRegion::findImportantSpots);
                smallRegions.forEach(smallRegion::reverseBFS);
            }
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

        public Long solutionPart2() {
            Set<List<Coord2D>> visited = new HashSet<>();
            PriorityQueue<Part2State> pq = new PriorityQueue<>(500, (a,b) -> {
                int aScore = a.maxStepsToEnd + a.steps;
                int bScore = b.maxStepsToEnd + b.steps;
                if (aScore < bScore) {
                    return -1;
                } else if (aScore > bScore) {
                    return 1;
                } else {
                    return Integer.compare(a.maxStepsToEnd, b.maxStepsToEnd);
                }
            });
            smallRegions.stream().forEach(sr -> sr.resetRobot(new ArrayList<>()));
            List<Coord2D> startingLocations = smallRegions.stream().map(smallRegion::getCurrentPoint).toList();
            List<Coord2D> endingLocations = smallRegions.stream().map(smallRegion::getEndingPoint).toList();
            int maxStepsToEnd = smallRegions.stream()
                    .map(sr -> sr.getDistanceToShelter()[sr.currentPoint.x][sr.currentPoint.y])
                    .max(Comparator.naturalOrder()).orElse(Integer.MAX_VALUE/8);
            Part2State state = new Part2State(startingLocations, endingLocations, 0, maxStepsToEnd);
            pq.add(state);
            int count = 0;
            int maxSteps = 0;
            while (!pq.isEmpty()) {
                Part2State current = pq.poll();
                maxSteps = Integer.max(maxSteps, current.getSteps());
                count++;
                if (count % 1000 == 0) {
                    //System.out.println("Count: " + count + " | maxSteps: " + maxSteps);
                }
                for (int i = 0; i < smallRegions.size(); i++) {
                    smallRegions.get(i).setCurrentPoint(current.getCurrentLocations().get(i));
                }
                if (smallRegions.stream().allMatch(smallRegion::inShelter)) {
                    System.out.println("Number of moves: " + current.getSteps());
                    return (long) current.getSteps();
                }
                if (visited.contains(current.getCurrentLocations())) {
                    continue;
                }
                visited.add(current.getCurrentLocations());
                List<Map<Character, Coord2D>> nextSteps = smallRegions.stream().map(smallRegion::part2Steps).toList();
                Map<Character, List<Coord2D>> orderedNextsteps = new HashMap<>();
                for(Character c : List.of('U', 'D', 'L', 'R')) {
                    orderedNextsteps.put(c, nextSteps.stream().map(ns -> ns.get(c)).toList());
                }
                for(Map.Entry<Character, List<Coord2D>> entry : orderedNextsteps.entrySet()) {
                    if (visited.contains(entry.getValue())) {
                        continue;
                    }
                    List<Coord2D> nextLocations = entry.getValue();
                    int nextMaxSteps = 0;
                    for (int i = 0; i < nextLocations.size(); i++) {
                        Coord2D pos = nextLocations.get(i);
                        int d = smallRegions.get(i).getDistanceToShelter()[pos.x][pos.y];
                        nextMaxSteps = Math.max(nextMaxSteps, d);
                    }
                    Part2State newState = new Part2State(entry.getValue(), current.getCurrentLocations(), current.getSteps() + 1, nextMaxSteps);
                    pq.add(newState);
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

}
