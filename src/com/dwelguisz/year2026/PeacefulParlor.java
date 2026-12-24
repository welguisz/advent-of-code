package com.dwelguisz.year2026;

import com.dwelguisz.base.AoCDay;
import com.dwelguisz.utilities.Coord2D;
import com.dwelguisz.utilities.Grid;
import com.google.common.collect.ImmutableMap;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.Value;
import lombok.experimental.NonFinal;
import org.apache.commons.lang3.tuple.Pair;

import java.time.Instant;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.Stack;
import java.util.stream.Collectors;

public class PeacefulParlor extends AoCDay {
    public static Map<Character, nextPieceCheck> CHECK_NEIGHBORS = new HashMap<>();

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
        createCheckMap();
        return Grid.createCharGrid(lines);
    }

    @Value
    public static class nextPieceCheck {
        Character value;
        Map<Coord2D, List<Character>> allowedPieces;

        public boolean isValidPiece(Map<Coord2D, Character> neighbors) {
            return allowedPieces.entrySet().stream()
                    .allMatch(e -> e.getValue().contains(neighbors.get(e.getKey())));
        }
    }

    public void createCheckMap() {
        CHECK_NEIGHBORS.put('|', new nextPieceCheck('|',
                Map.of(
                        new Coord2D(1, 0), List.of('|', '.', 'L', 'J'),
                        new Coord2D(-1, 0), List.of('|', '.', 'F', '7'),
                        new Coord2D(0, -1), List.of('|', '.', '#', 'J', '7'),
                        new Coord2D(0, 1), List.of('|', '.', '#', 'L', 'F')
                )));
        CHECK_NEIGHBORS.put('-', new nextPieceCheck('-',
                Map.of(
                        new Coord2D(0, 1), List.of('-', '.', '7', 'J'),
                        new Coord2D(0, -1), List.of('-', '.', 'F', 'L'),
                        new Coord2D(-1, 0), List.of('#', '.', '-', 'L', 'J'),
                        new Coord2D(1, 0), List.of('#', '.', '-', 'F', '7')
                )));
        CHECK_NEIGHBORS.put('F', new nextPieceCheck('F',
                Map.of(
                        new Coord2D(1, 0), List.of('|', 'L', 'J', '.'),
                        new Coord2D(0, 1), List.of('-', '7', '.', 'J'),
                        new Coord2D(-1, 0), List.of('#', '.', 'L', '-', 'J'),
                        new Coord2D(0, -1), List.of('#', '7', '|', '.', 'J')
                )));
        CHECK_NEIGHBORS.put('7', new nextPieceCheck('7',
                Map.of(
                        new Coord2D(0, -1), List.of('-', 'F', '.', 'L'),
                        new Coord2D(1, 0), List.of('|', 'J', '.', 'L'),
                        new Coord2D(-1, 0), List.of('#', '.', 'L', '-', 'J'),
                        new Coord2D(0, 1), List.of('#', 'F', '|', '.', 'L')
                )));
        CHECK_NEIGHBORS.put('L', new nextPieceCheck('L',
                Map.of(
                        new Coord2D(-1, 0), List.of('|', 'F', '.', '7'),
                        new Coord2D(0, 1), List.of('-', 'J', '.', '7'),
                        new Coord2D(1, 0), List.of('7', 'F', '-', '#', '.'),
                        new Coord2D(0, -1), List.of('7', 'J', '|', '#', '.')
                )));
        CHECK_NEIGHBORS.put('J', new nextPieceCheck('J',
                Map.of(
                        new Coord2D(-1, 0), List.of('|', 'F', '.', '7'),
                        new Coord2D(0, -1), List.of('-', 'F', '.', 'L'),
                        new Coord2D(1, 0), List.of('-', '#', '.', 'F', '7'),
                        new Coord2D(0, 1), List.of('|', '#', '.', 'F', 'L')
                )));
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
            Map<Integer, PriorityQueue<Pair<Coord2D, List<Character>>>> constrainedPieces = findConstrainedPieces(grid, new Coord2D(0,0));
            if (!constrainedPieces.getOrDefault(1, new PriorityQueue<>()).isEmpty()) {
                placed = true;
                constrainedPieces.get(1).stream().forEach(p -> grid[p.getLeft().x][p.getLeft().y] = p.getRight().get(0));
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

    public static Map<Character, List<Coord2D>> ALLOWED_NEXT_STEPS = Map.of(
            '-', List.of(new Coord2D(0, -1), new Coord2D(0, 1)),
            '|', List.of(new Coord2D(-1, 0), new Coord2D(1, 0)),
            'F', List.of(new Coord2D(0, 1), new Coord2D(1, 0)),
            '7', List.of(new Coord2D(1, 0), new Coord2D(0, -1)),
            'L', List.of(new Coord2D(-1, 0), new Coord2D(0, 1)),
            'J', List.of(new Coord2D(-1, 0), new Coord2D(0, -1)),
            '#', new ArrayList<>()
    );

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

    Map<Integer, PriorityQueue<Pair<Coord2D,List<Character>>>> findConstrainedPieces(char[][] grid, Coord2D currentPosition) {

        Map<Integer, PriorityQueue<Pair<Coord2D,List<Character>>>> constrainedPieces = new HashMap<>();
        for (int i = 0; i < grid.length; i++) {
            for (int j = 0; j < grid[0].length; j++) {
                if (grid[i][j] == '.') {
                    Map<Coord2D, Character> neighbors = new HashMap<>();
                    neighbors.put(new Coord2D(-1, 0), getGrid(grid, i - 1, j));
                    neighbors.put(new Coord2D(0, -1), getGrid(grid, i, j - 1));
                    neighbors.put(new Coord2D(1, 0), getGrid(grid, i + 1, j));
                    neighbors.put(new Coord2D(0, 1), getGrid(grid, i, j + 1));
                    List<Character> possibleChars = new ArrayList<>();
                    for (Map.Entry<Character, nextPieceCheck> check : CHECK_NEIGHBORS.entrySet()) {
                        if (check.getValue().isValidPiece(neighbors)) {
                            possibleChars.add(check.getKey());
                        }
                    }
                    constrainedPieces.computeIfAbsent(possibleChars.size(), k -> new PriorityQueue<>(500,
                            Comparator.comparingInt(a -> a.getLeft().manhattanDistance(currentPosition)))
                            ).add(Pair.of(new Coord2D(i,j), possibleChars));
                }
            }
        }
        return constrainedPieces;
    }

    @Value
    @RequiredArgsConstructor
    public static class PCBState {
        Coord2D position;
        Character previousPiece;
        @NonFinal
        @Setter
        @Getter
        Character piece;
        @NonFinal
        @Setter
        @Getter
        int mostConstrainedPieceSize = 1;
        @NonFinal
        @Setter
        @Getter
        Map<Integer, PriorityQueue<Pair<Coord2D, List<Character>>>> constrainedPieces;
        @NonFinal
        @Setter
        @Getter
        List<Character> piecesToTry;
        @NonFinal
        @Setter
        @Getter
        List<Coord2D> forcedCells = new ArrayList<>();
        @NonFinal
        @Setter
        @Getter
        boolean placed = false;
        @NonFinal
        @Setter
        @Getter
        boolean deadSpotDetected = false;
        @NonFinal
        @Setter
        @Getter
        boolean loopDetected = false;
        @NonFinal
        @Setter
        @Getter
        boolean done = false;

        public Character nextPiece() {
            if (piecesToTry.isEmpty()) {
                piece = null;
                return null;
            }
            piece = piecesToTry.remove(0);
            return piece;
        }

        public boolean noValidPieces() {
            return piecesToTry.isEmpty();
        }

        public boolean isValid() {
            return !(deadSpotDetected || loopDetected);
        }

        private static List<Coord2D> NEIGHBORS = List.of(new Coord2D(1,0), new Coord2D(-1,0), new Coord2D(0,1), new Coord2D(0,-1));
        private static List<Character> TRACE_PIECES = List.of('|', '-', 'F', 'L', '7', 'J');

        public void updateCellsWithOnlyOneChoice(char[][]grid, int totalActiveSpaces) {
            Set<Coord2D> visited = new HashSet<>();
            Coord2D currentPosition = new Coord2D(position.x, position.y);
            Deque<Coord2D> queue = new ArrayDeque<>();
            queue.add(currentPosition);
            while (!queue.isEmpty()) {
                Coord2D current = queue.remove();
                visited.add(current);
                List<Coord2D> nextPos = NEIGHBORS.stream().map(p -> p.add(current))
                        .filter(p -> !visited.contains(p))
                        .filter(p -> getGrid(grid, p.x, p.y) != '#')
                        .toList();
                for (Coord2D next : nextPos) {
                    if (grid[next.x][next.y] != '.') {
                        continue;
                    }
                    Map<Coord2D, Character> neighbors = new HashMap<>();
                    neighbors.put(new Coord2D(-1, 0), getGrid(grid, next.x - 1, next.y));
                    neighbors.put(new Coord2D(0, -1), getGrid(grid, next.x, next.y - 1));
                    neighbors.put(new Coord2D(1, 0), getGrid(grid, next.x + 1, next.y));
                    neighbors.put(new Coord2D(0, 1), getGrid(grid, next.x, next.y + 1));
                    List<Character> possibleChars = new ArrayList<>();
                    for (Map.Entry<Character, nextPieceCheck> check : CHECK_NEIGHBORS.entrySet()) {
                        if (check.getValue().isValidPiece(neighbors)) {
                            possibleChars.add(check.getKey());
                        }
                    }
                    if (possibleChars.isEmpty()) {
                        deadSpotDetected = true;
                        undoForcedCells(grid);
                        return;
                    }
                    if (possibleChars.size() == 1) {
                        grid[next.x][next.y] = possibleChars.get(0);
                        forcedCells.add(new Coord2D(next.x, next.y));
                        int loopStatus = checkLoopStatus(grid, next, totalActiveSpaces);
                        if (loopStatus == -1) {
                            loopDetected = true;
                            undoForcedCells(grid);
                            return;
                        } else if (loopStatus == 1) {
                            done = true;
                        }
                        queue.add(next);
                        queue.addAll(NEIGHBORS.stream()
                                .map(next::add)
                                .filter(p -> !List.of('#','.').contains(getGrid(grid, p.x, p.y)))
                                .filter(p -> !visited.contains(p)).toList());

                    }
                }

            }
        }

        public void undoForcedCells(char[][] grid) {
            for(Coord2D force: forcedCells) {
                grid[force.x][force.y] = '.';
            }
            forcedCells.clear();
        }

        public Pair<Coord2D, List<Character>> getNextState(char[][] grid) {
            Set<Coord2D> visited = new HashSet<>();
            Coord2D currentPosition = new Coord2D(position.x, position.y);
            PriorityQueue<Coord2D> queue = new PriorityQueue<>(500, Comparator.comparingInt(a -> a.manhattanDistance(currentPosition)));
            queue.add(currentPosition);
            int currentSize = 100;
            Pair<Coord2D, List<Character>> currentSelection = null;
            while (!queue.isEmpty()) {
                Coord2D current = queue.poll();
                if (visited.contains(current)) {
                    continue;
                }
                visited.add(current);
                List<Coord2D> nextPos = NEIGHBORS.stream().map(p -> p.add(current))
                        .filter(p -> !visited.contains(p))
                        .filter(p -> getGrid(grid, p.x, p.y) != '#')
                        .toList();
                List<Coord2D> nextItems = NEIGHBORS.stream().map(p -> p.add(current))
                        .filter(p -> !visited.contains(p)).toList();
                queue.addAll(nextItems);
                for (Coord2D next : nextPos) {
                    if (grid[next.x][next.y] != '.') {
                        continue;
                    }
                    Map<Coord2D, Character> neighbors = new HashMap<>();
                    neighbors.put(new Coord2D(-1, 0), getGrid(grid, next.x - 1, next.y));
                    neighbors.put(new Coord2D(0, -1), getGrid(grid, next.x, next.y - 1));
                    neighbors.put(new Coord2D(1, 0), getGrid(grid, next.x + 1, next.y));
                    neighbors.put(new Coord2D(0, 1), getGrid(grid, next.x, next.y + 1));
                    List<Character> possibleChars = new ArrayList<>();
                    for (Map.Entry<Character, nextPieceCheck> check : CHECK_NEIGHBORS.entrySet()) {
                        if (check.getValue().isValidPiece(neighbors)) {
                            possibleChars.add(check.getKey());
                        }
                    }
                    if (possibleChars.isEmpty()) {
                        deadSpotDetected = true;
                        undoForcedCells(grid);
                        return null;
                    }
                    if (possibleChars.size() == 2) {
                        return Pair.of(next, possibleChars);
                    } else if (next.manhattanDistance(this.position) > 10 && currentSelection != null) {
                        return currentSelection;
                    }
                    if (currentSize > possibleChars.size()) {
                        currentSize = possibleChars.size();
                        currentSelection = Pair.of(next, possibleChars);
                    }
                }

            }
            return null;
        }

        public int checkLoopStatus(char[][] grid, Coord2D start, int totalActiveCells) {
            char startCh = getGrid(grid, start.x, start.y);
            if (startCh == '.' || startCh == '#') {
                return 0;
            }

            Coord2D prev = null;
            Coord2D curr = start;
            Set<Coord2D> seen = new HashSet<>();
            seen.add(curr);

            while (true) {
                char currCh = getGrid(grid, curr.x, curr.y);
                List<Coord2D> dirs = ALLOWED_NEXT_STEPS.getOrDefault(currCh, List.of());
                Coord2D next = null;

                for (Coord2D d : dirs) {
                    Coord2D cand = curr.add(d);
                    if (prev != null && cand.equals(prev)) {
                        continue;
                    }
                    char candCh = getGrid(grid, cand.x, cand.y);
                    if (candCh == '.' || candCh == '#') {
                        continue;
                    }
                    Coord2D backDir = new Coord2D(-d.x, -d.y);
                    List<Coord2D> candDirs = ALLOWED_NEXT_STEPS.getOrDefault(candCh, List.of());
                    if (candDirs.contains(backDir)) {
                        next = cand;
                        break;
                    }
                }

                if (next == null) {
                    return 0;
                }

                if (seen.contains(next)) {
                    return (seen.size() == totalActiveCells) ? 1 : -1;
                }

                seen.add(next);
                prev = curr;
                curr = next;
            }
        }


        private char getGrid(char[][] grid, int row, int col) {
            if (row < 0 || row >= grid.length || col < 0 || col >= grid[0].length) {
                return '#';
            }
            return grid[row][col];
        }
    }

    boolean noOpenSpacesRemain(char[][] grid) {
        for (int i = 0; i < grid.length; i++) {
            for (int j = 0; j < grid[0].length; j++) {
                if (grid[i][j] == '.') {
                    return false;
                }
            }
        }
        return true;
    }

    int countOpenSpaces(char[][] grid) {
        int count = 0;
        for (int i = 0; i < grid.length; i++) {
            for (int j = 0; j < grid[0].length; j++) {
                if (grid[i][j] == '.') {
                    count++;
                }
            }
        }
        return count;
    }

    Long solutionPart2(char[][] tgrid) {
        char[][] grid = copyGrid(tgrid);
        Map<Integer, PriorityQueue<Pair<Coord2D, List<Character>>>> constrainedPoints = findConstrainedPieces(grid, new Coord2D(0,0));
        int leastPieces = 0;
        while(constrainedPoints.getOrDefault(leastPieces, new PriorityQueue<>()).isEmpty()) {
            leastPieces++;
        }
        int openSpaces = 0;
        int unknownSpaces = 0;
        for (int i = 0; i < grid.length; i++) {
            for (int j = 0; j < grid[0].length; j++) {
                openSpaces = grid[i][j] != '#' ? openSpaces + 1 : openSpaces;
                unknownSpaces = grid[i][j] == '.' ? unknownSpaces + 1 : unknownSpaces;
            }
        }

        Stack<PCBState> stack = new Stack<>();
        Pair<Coord2D, List<Character>> tmp = constrainedPoints.get(leastPieces).poll();
        Coord2D start = tmp.getLeft();
        PCBState current = new PCBState(start, grid[start.x][start.y]);
        current.setPiecesToTry(tmp.getRight());
        while (!stack.isEmpty() || !current.noValidPieces()) {
            Coord2D pos = current.getPosition();
            Character piece = current.nextPiece();
            boolean placed = current.isPlaced();
            if(noOpenSpacesRemain(grid)) {
                if (gridDone(grid)) {
                    return countKnownItems(grid);
                }
                current.undoForcedCells(grid);
                grid[pos.x][pos.y] = '.';
                continue;

            }
            //Place piece and fill as much as possible
            if (placed) {
                current.undoForcedCells(grid);
                grid[pos.x][pos.y] = '.';
                current.setPlaced(false);
            }
            if (piece == null) {
                current.undoForcedCells(grid);
                grid[pos.x][pos.y] = '.';
                current = stack.pop();
                continue;
            }
            grid[pos.x][pos.y] = piece;
            int loopDetection = current.checkLoopStatus(grid, pos, openSpaces);
            if (loopDetection == -1) {
                current.undoForcedCells(grid);
                grid[pos.x][pos.y] = '.';
                continue;
            }
            if (loopDetection == 1) {
                return countKnownItems(grid);
            }
            current.setPlaced(true);
            current.updateCellsWithOnlyOneChoice(grid, openSpaces);
            //dead-end or loop detected
            if (current.isDone()) {
                return countKnownItems(grid);
            }
            if (!current.isValid()) {
                current.undoForcedCells(grid); //is this needed?
                grid[pos.x][pos.y] = '.';
                current.setDeadSpotDetected(false);
                current.setLoopDetected(false);
                continue;
            }
            Pair<Coord2D, List<Character>> nextState = current.getNextState(grid);
            if (!current.isValid()) {
                current.undoForcedCells(grid); //is this needed?
                grid[pos.x][pos.y] = '.';
                current.setDeadSpotDetected(false);
                current.setLoopDetected(false);
                continue;
            }
            if (nextState == null && !stack.isEmpty()) {
                if (noOpenSpacesRemain(grid)) {
                    if (gridDone(grid)) {
                        return countKnownItems(grid);
                    }
                    current.undoForcedCells(grid);
                    grid[pos.x][pos.y] = '.';
                    if (current.noValidPieces()) {
                        current = stack.pop();
                        pos = current.getPosition();
                        current.undoForcedCells(grid);
                        grid[pos.x][pos.y] = '.';
                        current = stack.pop();
                    }
                    continue;
                }
            }
            if (nextState == null && stack.isEmpty()) {
                break;
            }
            PCBState nextPCB = new PCBState(nextState.getKey(), grid[nextState.getKey().x][nextState.getKey().y]);
            nextPCB.setPiecesToTry(nextState.getValue());
            //current.getNextState(false);
            stack.push(current);
            current = nextPCB;
        }
        return countKnownItems(grid);
    }

    public boolean gridDone(char[][] grid) {
        Coord2D startingPoint = null;
        for (int i = 0; i < grid.length; i++) {
            for (int j = 0; j < grid[0].length; j++) {
                if (grid[i][j] != '#') {
                    startingPoint = new Coord2D(i, j);
                    break;
                }
                if (startingPoint != null) {
                    break;
                }
            }
        }
        int totalPieces = 0;
        for(int i = 0; i < grid.length; i++) {
            for(int j = 0; j < grid[0].length; j++) {
                if (grid[i][j] != '#') {
                    totalPieces++;
                }
            }
        }
        Set<Coord2D> seen = new HashSet<>();
        Coord2D currentPoint = new Coord2D(startingPoint.x, startingPoint.y);
        Coord2D previous = null;
        while(true) {
            if (seen.contains(currentPoint)) {
                return seen.size() == totalPieces;
            }
            char currentPiece = grid[currentPoint.x][currentPoint.y];
            List<Coord2D> nextSteps = ALLOWED_NEXT_STEPS.get(currentPiece);
            final Coord2D cp = new Coord2D(currentPoint.x, currentPoint.y);
            List<Coord2D> nextPosition = nextSteps.stream().map(p -> p.add(cp)).collect(Collectors.toList());
            //not valid since this hits a # which is not possible
            if (nextPosition.stream().anyMatch(p -> getGrid(grid,p.x,p.y) == '#')) {
                return false;
            }
            final Coord2D prevP = (previous == null) ? null : new Coord2D(previous.x, previous.y);
            Coord2D next = (previous == null) ? nextPosition.get(0) : nextPosition.stream().filter(p -> !prevP.equals(p)).toList().get(0);
            Character nextPiece = getGrid(grid,next.x,next.y);
            Coord2D diff = currentPoint.add(next.multiply(-1));
            if (ALLOWED_NEXT_STEPS.get(nextPiece).contains(diff)) {
                seen.add(currentPoint);
                previous = currentPoint;
                currentPoint = next;
            } else {
                return false;
            }
        }
    }

    public char[][] copyGrid(char[][] grid) {
        char[][] copy = new char[grid.length][grid[0].length];
        for (int i = 0; i < grid.length; i++) {
            for (int j = 0; j < grid[0].length; j++) {
                copy[i][j] = grid[i][j];
            }
        }
        return copy;
    }

}