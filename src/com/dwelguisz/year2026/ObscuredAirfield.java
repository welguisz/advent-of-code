package com.dwelguisz.year2026;

import com.dwelguisz.base.AoCDay;
import com.dwelguisz.utilities.Coord2D;

import java.time.Instant;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.stream.Collectors;

public class ObscuredAirfield extends AoCDay {
    public void solve() {
        timeMarkers[0] = Instant.now().toEpochMilli();
        List<String> lines = readResoruceFile(2026, 6, false, 0);
        Integer[][] grid  = parseLines(lines);
        timeMarkers[1] = Instant.now().toEpochMilli();
        part1Answer = solutionPart1(grid);
        timeMarkers[2] = Instant.now().toEpochMilli();
        part2Answer = solutionPart2(grid);
        timeMarkers[3] = Instant.now().toEpochMilli();
        printExplanation = true;
    }

    Integer[][] parseLines(List<String> lines) {
        Map<Integer, Queue<Integer>> nodes = new HashMap<>();
        for (String line : lines) {
            String[] split = line.split("-");
            Integer node = Integer.parseInt(split[0]);
            Set<Integer> dest = Arrays.stream(split[1].split(",")).map(Integer::parseInt).collect(Collectors.toSet());
            nodes.computeIfAbsent(node, k -> new LinkedList<>()).addAll(dest);
            for(Integer destNode : dest) {
                nodes.computeIfAbsent(destNode, k -> new LinkedList<>()).add(node);
            }
        }
        return buildGrid(nodes);
    }

    public Integer[][] buildGrid(Map<Integer, Queue<Integer>> nodes) {
        List<Integer> corners = nodes.entrySet().stream()
                .filter(e -> e.getValue().size() == 2)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
        Map<Integer, Coord2D> grid = new HashMap<>();
        Set<Coord2D> coordinateSet = new HashSet<>();
        int size = (int) Math.sqrt(nodes.size());
        Integer[][] gridMap = new Integer[size][size];
        Integer firstCorner = corners.get(0);
        Queue<Integer> queue = new LinkedList<>();
        queue.add(firstCorner);
        Set<Integer> visited = new HashSet<>();
        int x = 0;
        int y = 0;
        while (!queue.isEmpty()) {
            Integer curr = queue.poll();
            if (visited.contains(curr)) {
                continue;
            }
            List<Integer> alreadySeenbyNode = nodes.get(curr).stream()
                    .filter(i -> visited.contains(i))
                    .collect(Collectors.toList());
            if (alreadySeenbyNode.isEmpty()) {
                x = 0;
                y = 0;
                gridMap[y][x] = curr;
                grid.put(curr, new Coord2D(y, x));
                coordinateSet.add(new Coord2D(y, x));
                queue.addAll(nodes.get(curr));
                visited.add(curr);
            } else if (alreadySeenbyNode.size() == 1) {
                Queue<Integer> nodesSeen = nodes.get(curr);
                Integer seen = alreadySeenbyNode.get(0);
                if (nodesSeen.size() <= 3) {
                    if (nodes.get(seen).size() == 2) {
                        Coord2D cornerLocation = grid.get(seen);
                        Coord2D incX = cornerLocation.add(new Coord2D(0,1));
                        Coord2D incY = cornerLocation.add(new Coord2D(1,0));
                        Coord2D nextPlacement = coordinateSet.contains(incX) ? incY : incX;
                        grid.put(curr, nextPlacement);
                        gridMap[nextPlacement.x][nextPlacement.y] = curr;
                        queue.addAll(nodes.get(curr));
                        coordinateSet.add(nextPlacement);
                        visited.add(curr);
                    } else if (nodes.get(seen).size() == 3) {
                        Coord2D edgeLocation = grid.get(seen);
                        Coord2D incX = edgeLocation.add(new Coord2D(0,1));
                        Coord2D incY = edgeLocation.add(new Coord2D(1,0));
                        Coord2D nextPlacement = coordinateSet.contains(incX) ? incY : incX;
                        grid.put(curr, nextPlacement);
                        gridMap[nextPlacement.x][nextPlacement.y] = curr;
                        queue.addAll(nodes.get(curr));
                        coordinateSet.add(nextPlacement);
                        visited.add(curr);
                    }
                }
            } else {
                int node1 = alreadySeenbyNode.get(0);
                int node2 = alreadySeenbyNode.get(1);
                Coord2D location1 = grid.get(node1);
                Coord2D location2 = grid.get(node2);
                Coord2D nextPlacement = new Coord2D(Math.max(location1.x, location2.x), Math.max(location1.y, location2.y));
                grid.put(curr, nextPlacement);
                gridMap[nextPlacement.x][nextPlacement.y] = curr;
                queue.addAll(nodes.get(curr));
                coordinateSet.add(nextPlacement);
                visited.add(curr);
            }
        }
        return gridMap;
    }

    Integer solutionPart1(Integer[][] grid) {
        int length = grid.length;
        int half = length / 2;
        return grid[half][half];
    }

    Coord2D solutionPart2(Integer[][] grid) {
        Coord2D expectedLocation1 = new Coord2D(47, 30);
        Coord2D expectedLocation2 = new Coord2D(29, 59);
        Coord2D expectedLocation3 = new Coord2D(56, 35);
        Coord2D location1 = new Coord2D(-1, -1);
        Coord2D location2 = new Coord2D(-1, -1);
        Coord2D location3 = new Coord2D(-1, -1);
        Coord2D diff1 = expectedLocation1.add(location1.multiply(-1));
        Coord2D diff2 = expectedLocation2.add(location2.multiply(-1));
        Coord2D diff3 = expectedLocation3.add(location3.multiply(-1));
        int transformNumber = 0;
        while (!diff1.equals(diff2) && !diff1.equals(diff3) && transformNumber < 16) {
            for (int y = 0; y < grid.length; y++) {
                for (int x = 0; x < grid.length; x++) {
                    if (grid[y][x] == 1) {
                        location1 = new Coord2D(y, x);
                    }
                    if (grid[y][x] == 2) {
                        location2 = new Coord2D(y, x);
                    }
                    if (grid[y][x] == 3) {
                        location3 = new Coord2D(y, x);
                    }
                }
            }
            diff1 = expectedLocation1.add(location1.multiply(-1));
            diff2 = expectedLocation2.add(location2.multiply(-1));
            diff3 = expectedLocation3.add(location3.multiply(-1));
            if (!diff1.equals(diff2) && !diff1.equals(diff3)) {
                transformNumber++;
                if (transformNumber % 8 == 0) {
                    grid = flipVerticalGrid(grid);
                    grid = flipHorizontalGrid(grid);
                } else if (transformNumber % 4 == 0) {
                    grid = flipVerticalGrid(grid);
                } else {
                    grid = rotateGrid(grid);
                }
            }
        }
        Coord2D location2026 = new Coord2D(-1, -1);
        for (int y = 0; y < grid.length; y++) {
            for (int x = 0; x < grid.length; x++) {
                if (grid[y][x] == 2026) {
                    location2026 = new Coord2D(y, x);
                    break;
                }
            }
        }
        return location2026.add(diff1);
    }

    Integer[][] flipVerticalGrid(Integer[][] grid) {
        int length = grid.length;
        Integer[][] newGrid = new Integer[grid.length][grid.length];
        for (int y = 0; y < grid.length; y++) {
            for (int x = 0; x < grid.length; x++) {
                newGrid[y][x] = grid[y][length-(x+1)];
            }
        }
        return newGrid;
    }

    Integer[][] flipHorizontalGrid(Integer[][] grid) {
        int length = grid.length;
        Integer[][] newGrid = new Integer[grid.length][grid.length];
        for (int y = 0; y < grid.length; y++) {
            for (int x = 0; x < grid.length; x++) {
                newGrid[y][x] = grid[length-(y+1)][length-(x+1)];
            }
        }
        return newGrid;
    }

    Integer[][] rotateGrid(Integer[][] grid) {
        int length = grid.length;
        Integer[][] newGrid = new Integer[grid.length][grid.length];
        for (int y = 0; y < grid.length; y++) {
            for (int x = 0; x < grid.length; x++) {
                newGrid[y][x] = grid[y][x];
            }
        }
        for(int i = 0; i < newGrid.length; i++) {
            int left = 0;
            int right = newGrid.length - 1;
            while (left < right) {
                int temp = newGrid[i][left];
                newGrid[i][left] = newGrid[i][right];
                newGrid[i][right] = temp;
                left++;
                right--;
            }
        }
        return newGrid;
    }
}
