package com.dwelguisz.year2026;

import com.dwelguisz.base.AoCDay;
import com.dwelguisz.utilities.Coord2D;
import com.dwelguisz.utilities.Grid;
import lombok.EqualsAndHashCode;
import lombok.Value;
import org.apache.commons.lang3.tuple.Pair;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class AoC2026Day12 extends AoCDay {

    @Value
    public static class WorkshopRoom {
        Character name;
        char[][] recursive;
        char[][] mundane;
        Coord2D topOpening;
        Coord2D bottomOpening;
        Coord2D leftOpening;
        Coord2D rightOpening;
    }

    public record MemoizationKey(int level,
                                 char room,
                                 Coord2D entryPoint,
                                 boolean unconstrainedStart,
                                 boolean rootEntry,
                                 Coord2D inDirection,
                                 Coord2D outDirection)
    {
        public MemoizationKey {
            if (rootEntry && unconstrainedStart) {
                entryPoint = null;
            }
        }

        public static MemoizationKey rootLeftColumn(int level, char room, Coord2D outDirection) {
            Coord2D left = new Coord2D(0, 1);
            return new MemoizationKey(level, room, null, true, true, left, outDirection);
        }

        public static MemoizationKey childKey(int level,
                                              char room,
                                              Coord2D entryPoint,
                                              boolean unconstrainedStart,
                                              Coord2D inDirection,
                                              Coord2D outDirection) {
            return new MemoizationKey(level, room, entryPoint, unconstrainedStart, false, inDirection, outDirection);
        }
    }

    public record ExitState(long steps, Coord2D exitPoint) {}
    Map<Character, WorkshopRoom> values;

    Map<MemoizationKey, List<ExitState>> stepsPerRoom = new HashMap<>();

    public void solve() {
        timeMarkers[0] = Instant.now().toEpochMilli();
        List<String> lines = readResoruceFile(2026, 12, true, 0);
        values = parseLines(lines);
        timeMarkers[1] = Instant.now().toEpochMilli();
        part1Answer = solutionPart1(values);
        timeMarkers[2] = Instant.now().toEpochMilli();
        part2Answer = solutionPart2();
        timeMarkers[3] = Instant.now().toEpochMilli();
        printExplanation = true;
    }

    Map<Character, WorkshopRoom> parseLines(List<String> lines) {
        Map<Character, WorkshopRoom> rooms = new HashMap<>();
        Pattern roomPattern = Pattern.compile("Room \\\"([A-Za-z0-9])\\\"");
        List<String> chunks = Arrays.stream(lines.stream().collect(Collectors.joining("\n")).split("\n\n\n")).toList();
        for(String chunk : chunks) {
            List<String> smallerChunk = Arrays.stream(chunk.split("\n\n")).toList();
            String room = smallerChunk.get(0);
            List<String> recursiveStr = Arrays.stream(smallerChunk.get(1).split("\n")).toList();
            List<String> mundaneStr = Arrays.stream(smallerChunk.get(2).split("\n")).toList();
            Matcher matcher = roomPattern.matcher(room);
            if (matcher.find()) {
                room = matcher.group(1);
            }
            char[][] recursive = Grid.createCharGrid(recursiveStr);
            char[][] mundane = Grid.createCharGrid(mundaneStr);
            rooms.put(room.charAt(0), new WorkshopRoom(room.charAt(0), recursive, mundane, findTopOpening(mundane), findBottomOpening(mundane), findLeftOpening(mundane), findRightOpening(mundane)));
        }
        return rooms;
    }

    Coord2D findTopOpening(char[][] grid) {
        for (int j = 0; j < grid[0].length; j++) {
            if (grid[0][j] == '.') {
                return new Coord2D(0, j);
            }
        }
        return null;
    }

    Coord2D findBottomOpening(char[][] grid) {
        int bottom = grid.length - 1;
        for (int j = 0; j < grid[bottom].length; j++) {
            if (grid[bottom][j] == '.') {
                return new Coord2D(bottom, j);
            }
        }
        return null;
    }

    Coord2D findLeftOpening(char[][] grid) {
        for (int i = 0; i < grid.length; i++) {
            if (grid[i][0] == '.') {
                return new Coord2D(i, 0);
            }
        }
        return null;
    }

    Coord2D findRightOpening(char[][] grid) {
        int right = grid[0].length - 1;
        for (int i = 0; i < grid.length; i++) {
            if (grid[i][right] == '.') {
                return new Coord2D(i, right);
            }
        }
        return null;
    }

    @Value
    public static class WorkshopState {
        int level;
        char room;
        Coord2D location;
        Coord2D inDirection;
        Coord2D inputCoordinate;
        boolean unconstrainedStart;
        boolean atTheEnd;
        @EqualsAndHashCode.Exclude
        long steps;
    }

    List<Coord2D> exitDirection(Coord2D inDirection) {
        return DIRECTIONS.stream().filter(d -> !inDirection.add(d).equals(new Coord2D(0,0))).toList();
    }

    Long solutionPart1(Map<Character, WorkshopRoom> values) {
        MemoizationKey key = MemoizationKey.rootLeftColumn(TOP_LEVEL, 'T', new Coord2D(0, 1));
        return walkTheMap(values, key).stream().mapToLong(e -> e.steps)
                .filter(num -> num > 0)
                .min().orElse(-1L);
    }

    public static List<Coord2D> DIRECTIONS = List.of(new Coord2D(0, 1), new Coord2D(0, -1), new Coord2D(1, 0), new Coord2D(-1, 0));

    List<Pair<Coord2D, Character>> getNextStep(Map<Character, WorkshopRoom> values,
                                               char room,
                                               int level,
                                               Coord2D location,
                                               boolean atTheEnd,
                                               Coord2D outDirection
                                               ) {
        final char[][] grid = (level == 0) ? values.get(room).getMundane() : values.get(room).getRecursive();
        return DIRECTIONS.stream().map(ns -> ns.add(location))
                .map(nextLocation -> Pair.of(nextLocation, getCharInRoom(grid, nextLocation.x, nextLocation.y)))
                .filter(p -> p.getRight() != null)
                .filter(p -> {
                    char tmpChar = (atTheEnd && p.getLeft().add(location.multiply(-1)).equals(outDirection)) ? '@' : '#';
                    return p.getRight() != tmpChar;
                })
                .toList();
    }

    Character getCharInRoom(char[][] grid, int x, int y) {
        if ((x < 0) || (x >= grid.length) || (y < 0) || (y >= grid[0].length)) {
            return '#';
        }
        return grid[x][y];
    }

    List<Coord2D> getStartingRows(WorkshopRoom room, Coord2D inDirection) {
        List<Coord2D> rows = new ArrayList<>();
        if (inDirection.equals(new Coord2D(1,0))) { //top row
            for(int j = 0; j < room.getRecursive()[0].length; j++) {
                rows.add(new Coord2D(0,j));
            }
        } else if (inDirection.equals(new Coord2D(-1,0))) { //bottom row
            int bottom = room.getRecursive().length-1;
            for (int j = 0; j < room.getRecursive()[0].length; j++) {
                rows.add(new Coord2D(bottom,j));
            }
        } else if (inDirection.equals(new Coord2D(0,1))) { //left column
            for (int i = 0; i < room.getRecursive().length; i++) {
                rows.add(new Coord2D(i,0));
            }
        } else if (inDirection.equals(new Coord2D(0,-1))) { //right column
            int right = room.getRecursive()[0].length-1;
            for (int i = 0; i < room.getRecursive().length; i++) {
                rows.add(new Coord2D(i, right));
            }
        }
        return rows;
    }

    List<Coord2D> getEndingRows(WorkshopRoom room, Coord2D outDirection) {
        List<Coord2D> rows = new ArrayList<>();
        if (outDirection.equals(new Coord2D(-1,0))) { //top row
            for(int j = 0; j < room.getRecursive()[0].length; j++) {
                rows.add(new Coord2D(0,j));
            }
        } else if (outDirection.equals(new Coord2D(1,0))) { //bottom row
            int bottom = room.getRecursive().length-1;
            for (int j = 0; j < room.getRecursive()[0].length; j++) {
                rows.add(new Coord2D(bottom,j));
            }
        } else if (outDirection.equals(new Coord2D(0,-1))) { //left column
            for (int i = 0; i < room.getRecursive().length; i++) {
                rows.add(new Coord2D(i,0));
            }
        } else if (outDirection.equals(new Coord2D(0,1))) { //right column
            int right = room.getRecursive()[0].length-1;
            for (int i = 0; i < room.getRecursive().length; i++) {
                rows.add(new Coord2D(i, right));
            }
        }
        return rows;
    }

    boolean isValidExitState(WorkshopState state, MemoizationKey key) {
        return key.unconstrainedStart() || state.inDirection.equals(key.outDirection);
    }

    private static Integer TOP_LEVEL = 1;

    private String InitialSpaces(int level) {
        StringBuilder builder = new StringBuilder();
        for (int i = level; i < TOP_LEVEL; i++) {
            builder.append("  ");
        }
        builder.append("---");
        return builder.toString();
    }

    List<ExitState> walkTheMap(Map<Character, WorkshopRoom> values, MemoizationKey memoizationKey) {
        if (stepsPerRoom.containsKey(memoizationKey)) {
            System.out.println(InitialSpaces(memoizationKey.level) + "walkTheMap. Key hit. key: " + memoizationKey + " --> returns" + stepsPerRoom.get(memoizationKey));
            return stepsPerRoom.get(memoizationKey);
        }
        if (memoizationKey.level == 0) {
            List<ExitState> exitStates = singleDirectionWalk(values, memoizationKey);
            System.out.println(InitialSpaces(memoizationKey.level) + "walkTheMap. Level 0 walk. key: " + memoizationKey + " --> returns" + exitStates);
            stepsPerRoom.put(memoizationKey, exitStates);
            return exitStates;
        }
        System.out.println(InitialSpaces(memoizationKey.level) + "walkTheMap. With the key: " + memoizationKey);
        List<WorkshopState> startStates = new ArrayList<>();
        //depending on which side we come in, we have to get list of rooms on that row/column and initialize
        //So if memoizationKey has inDirection of (1,0), we need to get the top row.
        //Also applies for the endingLocation. For outDirection of (0,-1), we need to get columns on the right side of the grid
        List<Coord2D> startLocations;
        if (memoizationKey.rootEntry() && memoizationKey.unconstrainedStart()) {
            startLocations = getStartingRows(values.get(memoizationKey.room()), memoizationKey.inDirection());
        } else {
            Coord2D constrained = memoizationKey.entryPoint();
            startLocations = (constrained != null) ? List.of(constrained) : List.of();
        }
        List<Coord2D> endLocations = getEndingRows(values.get(memoizationKey.room()), memoizationKey.outDirection)
                .stream().filter(endLoc -> !startLocations.contains(endLoc)).collect(Collectors.toList());
        for (Coord2D startLocation : startLocations) {
            startStates.add(
                    new WorkshopState(
                            memoizationKey.level(),
                            memoizationKey.room(),
                            startLocation,
                            memoizationKey.inDirection,
                            startLocation,
                            memoizationKey.unconstrainedStart,
                            false,
                            0L)
            );
        }
        PriorityQueue<WorkshopState> queue = new PriorityQueue<>(500, Comparator.comparingLong(WorkshopState::getSteps));
        Set<WorkshopState> visited = new HashSet<>();
        queue.addAll(startStates);
        List<ExitState> exitStates = new ArrayList<>();
        while(!queue.isEmpty()) {
            WorkshopState state = queue.poll();
            if (visited.contains(state)) {
                continue;
            }
            visited.add(state);
            if (state.atTheEnd) {
                exitStates.add(new ExitState(state.steps, state.location));
                continue;
            }
            if(endLocations.contains(state.location) && isValidExitState(state, memoizationKey)) {
                WorkshopState terminalState = new WorkshopState(
                        state.level,
                        state.room,
                        state.location,
                        memoizationKey.outDirection,
                        state.inputCoordinate,
                        true,
                        true,
                        state.steps + 1
                );
                queue.add(terminalState);
                continue;
            }

            List<Pair<Coord2D, Character>> nextSteps = getNextStep(values,
                    state.getRoom(),
                    state.level,
                    state.location,
                    state.atTheEnd,
                    memoizationKey.outDirection);
            for (Pair<Coord2D, Character> step : nextSteps) {
                char nextRoomName = step.getRight();
                WorkshopRoom nextRoom = values.get(nextRoomName);
                if (nextRoom == null) {
                    continue;
                }
                Coord2D diff = step.getLeft().add(state.location.multiply(-1));
                int childLevel = state.level - 1;
                Coord2D childEntryPoint = (state.inputCoordinate == null) ?
                        null :
                        calculateStartPoint(nextRoom, childLevel, state.inputCoordinate, diff);
                boolean childUnconstrained = memoizationKey.unconstrainedStart;
                List<Coord2D> exitDirections = exitDirection(diff);
                for (Coord2D outDirection : exitDirections) {
//                    System.out.printf(
//                            "[L1 nextState] room=%c %s -> nextStep [room %c coord %s] | diff=%s, childUnconstrained=%b,  outDirection=%s\n",
//                            state.room,
//                            state.location,
//                            step.getRight(),
//                            step.getLeft(),
//                            diff,
//                            childUnconstrained,
//                            outDirection
//                    );
                    MemoizationKey key = MemoizationKey.childKey(
                            childLevel,
                            nextRoomName,
                            (childLevel == 0) ? normalizeChildEntryPoint(values.get(nextRoomName), childEntryPoint, diff) : childEntryPoint,
                            childUnconstrained,
                            diff,
                            outDirection);
//                    System.out.println("  key: " + key);
                    List<ExitState> result = walkTheMap(values, key);
//                    System.out.println("   -- [L1 ExitState]: " + result);
                    for (ExitState exitState : result) {
                        if (exitState.exitPoint == null || exitState.steps < 0L) {
                            continue;
                        }
                        Coord2D nextStartPoint = calculateStartPoint(
                                values.get(state.room),
                                state.level,
                                exitState.exitPoint,
                                diff
                        );
                        if (nextStartPoint == null) {
                            continue;
                        }
                        boolean reachesEnd = endLocations.contains(state.location) && diff.equals(memoizationKey.outDirection);

                        long nextStepsTotal = exitState.steps + state.steps + 1;
                        System.out.printf(
                                "%s[L1 hop] room=%c %s -> %s (room=%c, out=%s) | state.steps=%d + exitState.steps=%d + 1 = nextState.steps=%d%n | nextStartingPoint=%s\n",
                                InitialSpaces(key.level),
                                state.room,
                                state.location,
                                step.getLeft(),
                                nextRoomName,
                                outDirection,
                                state.steps,
                                exitState.steps,
                                nextStepsTotal,
                                nextStartPoint
                        );
                        WorkshopState nextState = new WorkshopState(
                                state.level,
                                state.getRoom(),
                                step.getLeft(),
                                diff,
                                nextStartPoint,
                                true,
                                reachesEnd,
                                nextStepsTotal);
                        System.out.println(InitialSpaces(key.level) + "nextState: " + nextState);
                        queue.add(nextState);
                    }
                }
            }
        }
        //If we reach this, we are in a dead-end. Make high number so this goes to the end of the queue
        stepsPerRoom.put(memoizationKey, exitStates);
        return exitStates;
    }

    Coord2D normalizeChildEntryPoint(WorkshopRoom room, Coord2D inDirection, Coord2D candidate) {
        Coord2D opening = openingForInDirection(room, inDirection);
        if (opening != null) {
            return opening;
        }
        return candidate;
    }

    private Coord2D openingForInDirection(WorkshopRoom room, Coord2D inDirection) {
        if (inDirection == null) {
            return null;
        }
        if (inDirection.equals(new Coord2D(0, 1))) {        // moving right -> enters via left edge
            return room.getLeftOpening();                  // [2,0]
        } else if (inDirection.equals(new Coord2D(0, -1))) { // moving left -> enters via right edge
            return room.getRightOpening();                 // [2,4]
        } else if (inDirection.equals(new Coord2D(1, 0))) {  // moving down -> enters via top edge
            return room.getTopOpening();                   // [0,2]
        } else if (inDirection.equals(new Coord2D(-1, 0))) { // moving up -> enters via bottom edge
            return room.getBottomOpening();                // [4,2]
        }
        return null;
    }
    Coord2D calculateStartPoint(WorkshopRoom room, int level, Coord2D exitPoint, Coord2D travellingDirection) {
        int topedge = 0;
        int bottomedge = (level == 0) ? room.getMundane().length -1 : room.getRecursive().length-1;
        int leftedge = 0;
        int rightedge = (level == 0) ? room.getMundane()[0].length -1 : room.getRecursive()[0].length-1;
        if (travellingDirection.equals(new Coord2D(0,1))) {
            return new Coord2D(leftedge, exitPoint.y);
        } else if (travellingDirection.equals(new Coord2D(0,-1))) {
            return new Coord2D(rightedge, exitPoint.y);
        } else if (travellingDirection.equals(new Coord2D(1,0))) {
            return new Coord2D(exitPoint.x, topedge);
        } else if (travellingDirection.equals(new Coord2D(-1,0))) {
            return new Coord2D(exitPoint.x, bottomedge);
        }
        return null;
    }

    //directionTravelling tells us where we are coming from.
    //For example, [0,1] -> We are coming from the left side and want to either go up, down, or to the right side
    //Others:
    //   [0,-1] -> From the right side. Go up, down, or to the left side
    //   [1,0]  -> From the top, Go down, to the left, or the right
    //   [-1,0] -> From the bottom. Go up, left, or right.

    public record MundaneState(Coord2D location, long steps) {}

    private List<Coord2D> getMundaneStartPoints(WorkshopRoom room, MemoizationKey key) {
        char[][] grid = room.getMundane();
        Coord2D start = key.entryPoint();

        if (start == null || !isOpenCell(grid, start)) {
            start = getOpeningForDirection(room, key.inDirection());
        }
        if (start == null || !isOpenCell(grid, start)) {
            return List.of();
        }
        return List.of(start);
    }

    private Coord2D getOpeningForDirection(WorkshopRoom room, Coord2D inDirection) {
        if (inDirection == null) {
            return null;
        }
        if (inDirection.equals(new Coord2D(0, 1))) {
            return room.getLeftOpening();
        } else if (inDirection.equals(new Coord2D(0, -1))) {
            return room.getRightOpening();
        } else if (inDirection.equals(new Coord2D(1, 0))) {
            return room.getTopOpening();
        } else if (inDirection.equals(new Coord2D(-1, 0))) {
            return room.getBottomOpening();
        }
        return null;
    }

    private boolean isOpenCell(char[][] grid, Coord2D coord) {
        if (coord == null || grid == null || grid.length == 0) {
            return false;
        }
        if (coord.x < 0 || coord.x >= grid.length || coord.y < 0 || coord.y >= grid[0].length) {
            return false;
        }
        return getCharInRoom(grid, coord.x, coord.y) != '#';
    }

    List<Coord2D> getMundaneEndingPoints(WorkshopRoom room, MemoizationKey key) {
        char[][] grid = room.getMundane();
        return getEndingRows(room, key.outDirection()).stream()
            .filter(c -> getCharInRoom(grid, c.x, c.y) != '#')
            .toList();
    }

    List<ExitState> singleDirectionWalk(Map<Character, WorkshopRoom> values, MemoizationKey key) {
        WorkshopRoom room = values.get(key.room);
//        System.out.println("topOpening: " + room.topOpening + " | bottomOpening: " + room.bottomOpening + " | leftOpening: " + room.leftOpening + " | rightOpening: " + room.rightOpening);
        System.out.println("  " + InitialSpaces(key.level) + "singleDirectionWalk. key: " + key);
        List<ExitState> exitStates = new ArrayList<>();
        if (room == null) {
//            System.out.println("Room is null");
            return List.of(new ExitState(-1L, null));
        }
        char[][] grid = room.getMundane();
        List<Coord2D> startingPoints = getMundaneStartPoints(room, key);
        List<Coord2D> endingPoints = getMundaneEndingPoints(room, key).stream().filter(l -> !startingPoints.contains(l)).toList();
        if (startingPoints.isEmpty() || endingPoints.isEmpty()) {
            if (startingPoints.isEmpty()) {
//                System.out.println("---startingPoints is empty");
//                System.out.println("  ---entryPoint: " + key.entryPoint);
//                System.out.println("  ---inDirection: " + key.inDirection);
//                System.out.println("  ---Room " + key.room + " ||| topOpening: " + room.topOpening + " | bottomOpening: " + room.bottomOpening + " | leftOpening: " + room.leftOpening + " | rightOpening: " + room.rightOpening);
            }
            if (endingPoints.isEmpty()) {
//                System.out.println("---endingPoints is empty");
            }
            return List.of(new ExitState(-1L, null));
        }
        Set<Coord2D> visited = new HashSet<>();
        PriorityQueue<MundaneState> queue = new PriorityQueue<>(300, Comparator.comparingLong(a -> a.steps));
        for(Coord2D startPoint : startingPoints) {
            queue.add(new MundaneState(startPoint, 0));
        }
        while (!queue.isEmpty()) {
            MundaneState state = queue.poll();
            if (visited.contains(state.location)) {
                continue;
            }
            if (endingPoints.contains(state.location)) {
                //System.out.println("Found an exit, logging now for level 0. steps: " + state.steps + ", location: " + state.location );
                exitStates.add(new ExitState(state.steps, state.location));
            }
            visited.add(state.location);
            List<Coord2D> neighbors = DIRECTIONS.stream().map(d -> d.add(state.location))
                    .filter(p -> !visited.contains(p))
                    .toList();
            for (Coord2D neighbor : neighbors) {
                char value = getCharInRoom(grid, neighbor.x, neighbor.y);
                if (value != '#') {
                    queue.add(new MundaneState(neighbor, state.steps + 1));
                }
            }
        }
        if (exitStates.isEmpty()) {
            System.out.println(InitialSpaces(key.level-2) + "exitStates is empty");
            return List.of(new ExitState(-1L, null));
        }
        System.out.println(InitialSpaces(key.level-2) + "exitStates: " + exitStates);
        return exitStates;
    }

    Coord2D getStartingPoint(WorkshopRoom room, Coord2D inDirection) {
        if (inDirection.equals(new Coord2D(0,1))) {
            return room.leftOpening;
        } else if (inDirection.equals(new Coord2D(0,-1))) {
            return room.rightOpening;
        } else if (inDirection.equals(new Coord2D(1,0))) {
            return room.topOpening;
        } else if (inDirection.equals(new Coord2D(-1,0))) {
            return room.bottomOpening;
        }
        return new Coord2D(1000,1000);
    }

    Coord2D getEndingPoint(WorkshopRoom room, Coord2D outDirection) {
        if (outDirection.equals(new Coord2D(0,1))) {
            return room.rightOpening;
        } else if (outDirection.equals(new Coord2D(0,-1))) {
            return room.leftOpening;
        } else if (outDirection.equals(new Coord2D(1,0))) {
            return room.bottomOpening;
        } else if (outDirection.equals(new Coord2D(-1,0))) {
            return room.topOpening;
        }
        return new Coord2D(1000,1000);
    }

    Long solutionPart2() {
        return 0L;
    }
}
