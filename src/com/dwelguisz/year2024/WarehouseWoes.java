package com.dwelguisz.year2024;

import com.dwelguisz.base.AoCDay;
import com.dwelguisz.utilities.Coord2D;

import java.time.Instant;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.dwelguisz.utilities.Grid.createCharGridMap;
import static com.dwelguisz.utilities.Grid.getStartingPoint;

public class WarehouseWoes extends AoCDay {

    Map<Coord2D, Character> grid = new HashMap<>();
    List<Character> moves = new ArrayList<>();
    Map<Character, Coord2D> MOVESMAP = Map.of('^', new Coord2D(-1, 0),
            '>', new Coord2D(0, 1), 'v', new Coord2D(1, 0),
            '<', new Coord2D(0, -1));

    public void solve() {
        timeMarkers[0] = Instant.now().toEpochMilli();
        List<String> lines = readResoruceFile(2024, 15, false, 0);
        timeMarkers[1] = Instant.now().toEpochMilli();
        parseLines(lines, false);
        part1Answer = solutionBothParts(false);
        timeMarkers[2] = Instant.now().toEpochMilli();
        parseLines(lines, true);
        part2Answer = solutionBothParts(true);
        timeMarkers[3] = Instant.now().toEpochMilli();
        printExplanation = true;
        documentation();
    }

    void parseLines(List<String> lines, boolean part2) {
        boolean map = true;
        moves = new ArrayList<>();
        List<String> gridLines = new ArrayList<>();
        for (String line : lines) {
            if (map) {
                if (part2) {
                    StringBuffer buffer = new StringBuffer();
                    for(char c : line.toCharArray()) {
                        if (c == 'O') {
                            buffer.append("[]");
                        } else if (c == '.') {
                            buffer.append("..");
                        } else if (c == '#') {
                            buffer.append("##");
                        } else if (c == '@') {
                            buffer.append("@.");
                        }
                    }
                    gridLines.add(buffer.toString());
                } else {
                    gridLines.add(line);
                }
            } else {
                moves.addAll(Arrays.stream(line.split("")).map(l -> l.toCharArray()[0]).toList());
            }
            if (line.length() == 0) {
                map = false;
            }
        }
        grid = createCharGridMap(gridLines);
    }

    long solutionBothParts(boolean part2) {
        Coord2D location = getStartingPoint(grid, '@');
        for (Character move : moves) {
            location = part2 ? movePart2(location, MOVESMAP.get(move)) : movePart1(location, MOVESMAP.get(move));
        }
        char filterChar = part2 ? '[' : 'O';
        return grid.entrySet().stream()
                .filter(e -> e.getValue() == filterChar)
                .map(e -> GPSValue(e.getKey()))
                .reduce(0L, Long::sum);
    }

    Coord2D movePart1(Coord2D location, Coord2D delta) {
        ArrayDeque<Coord2D> possibleMoves = new ArrayDeque<>();
        possibleMoves.add(location.add(delta));
        Map<Coord2D, Character> touchedCells = new HashMap<>();
        touchedCells.put(location, '@');
        while (!possibleMoves.isEmpty()) {
            Coord2D curr = possibleMoves.pop();
            if (touchedCells.containsKey(curr)) {
                continue;
            }
            touchedCells.put(curr, grid.get(curr));
            if (grid.get(curr) == '#') {
                return location;
            } else if (grid.get(curr) == 'O') {
                possibleMoves.add(curr.add(delta));
            }
        }
        touchedCells.keySet().stream().forEach(k -> grid.put(k, '.'));
        touchedCells.entrySet().stream()
                .filter(e -> e.getValue() != '.')
                .forEach(e -> grid.put(e.getKey().add(delta), e.getValue()));
        return location.add(delta);

    }

    Coord2D movePart2(Coord2D location, Coord2D delta) {
        ArrayDeque<Coord2D> possibleMoves = new ArrayDeque<>();
        possibleMoves.add(location.add(delta));
        Map<Coord2D, Character> touchedCells = new HashMap<>();
        touchedCells.put(location, '@');
        while (!possibleMoves.isEmpty()) {
            Coord2D curr = possibleMoves.pop();
            if (touchedCells.containsKey(curr)) {
                continue;
            }
            touchedCells.put(curr, grid.get(curr));
            if (grid.get(curr) == '#') {
                return location;
            } else if (grid.get(curr) == '[') {
                possibleMoves.add(curr.add(delta));
                possibleMoves.add(curr.add(new Coord2D(0,1)));
            } else if (grid.get(curr) == ']') {
                possibleMoves.add(curr.add(delta));
                possibleMoves.add(curr.add(new Coord2D(0,-1)));
            }
        }
        touchedCells.keySet().stream().forEach(k -> grid.put(k, '.'));
        touchedCells.entrySet().stream()
                .filter(e -> e.getValue() != '.')
                .forEach(e -> grid.put(e.getKey().add(delta), e.getValue()));
        return location.add(delta);
    }

    long GPSValue(Coord2D location) {
        return 100*location.x + location.y;
    }

    void documentation() {
        puzzleName = "Warehouse Woes";
        difficultLevel = "5 out of 10";
        inputDescription = "grid with a robot (`@`), boxes (`O`) and walls (`#`), a blank line, and then the moves";
        skills = List.of("Grids", "Simulation", "Breadth first search");
        setup = """
## Parsing
The grid is above the blank line. Below it, each character is a move for the robot.

## General approach to both parts
For each move, find everything that would be pushed. Start with the space in front of the robot. If there is a box, add the space in front of the box, and so on.

* If any of these is a wall, nothing moves.
* If not, clear all of the spaces and put everything back one space over.

The answer is the sum of `100 * row + column` for each box.
""";
        part1Solution = """
For part 1, each box is one space wide, so only one line of boxes can be pushed.
""";
        part2Solution = """
For part 2, everything except the robot is twice as wide, and a box is `[]`. When one half of a box is pushed, the other
half has to be added too. This means that one box can push two boxes when moving up or down.

Everything that is touched is kept in a map, so each space is only checked once.
""";
    }
}
