package com.dwelguisz.year2026;

import com.dwelguisz.base.AoCDay;
import com.dwelguisz.utilities.Coord2D;
import com.dwelguisz.utilities.Grid;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.Value;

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

public class UnfathomableWorkshop extends AoCDay {

    @Value
    public static class WorkshopRoom {
        Character name;
        char[][] recursive;
        char[][] mundane;

        public char[][] getGrid(int level) {
            return (level == 0) ? mundane : recursive;
        }

        public List<Coord2D> getTopRowOpenings(int level) {
            List<Coord2D> openings = new ArrayList<>();
            char[][] grid = getGrid(level);
            for (int j = 0; j < grid[0].length; j++) {
                if (grid[0][j] != '#') {
                    openings.add(new Coord2D(0, j));
                }
            }
            return openings;
        }

        public List<Coord2D> getBottomRowOpenings(int level) {
            List<Coord2D> openings = new ArrayList<>();
            char[][] grid = getGrid(level);
            int bottomEdge = grid.length - 1;
            for (int j = 0; j < grid[0].length; j++) {
                if (grid[bottomEdge][j] != '#') {
                    openings.add(new Coord2D(bottomEdge, j));
                }
            }
            return openings;
        }

        public List<Coord2D> getLeftColumnOpenings(int level) {
            List<Coord2D> openings = new ArrayList<>();
            char[][] grid = getGrid(level);
            for (int i = 0; i < grid.length; i++) {
                if (grid[i][0] != '#') {
                    openings.add(new Coord2D(i, 0));
                }
            }
            return openings;
        }

        public List<Coord2D> getRightColumnOpenings(int level) {
            List<Coord2D> openings = new ArrayList<>();
            char[][] grid = getGrid(level);
            int rightEdge = grid[0].length - 1;
            for (int i = 0; i < grid.length; i++) {
                if (grid[i][rightEdge] != '#') {
                    openings.add(new Coord2D(i, rightEdge));
                }
            }
            return openings;
        }
    }

    Map<Character, WorkshopRoom> values;
    Map<MemoizationKey, List<ExitChildLeaveState>> nextStates = new HashMap<>();

    public record MemoizationKey(char room, int level, Coord2D inputCoordinate, char direction) {}

    public record ExitChildTuple(Coord2D outputCoordinate, Character direction) {}

    public record ExitChildLeaveState(ExitChildTuple tuple, Long steps) {}

    @Value
    public static class ParentState {
        Coord2D currentLocation;
        Coord2D nextChildLocation;
        Character nextChildDirection;
        @EqualsAndHashCode.Exclude
        Long steps;
    }

    public static Map<Character, Coord2D> DIRECTION_TO_COORD_MAP = Map.of('U', new Coord2D(-1,0),
            'D', new Coord2D(1,0),
            'L', new Coord2D(0,-1),
            'R', new Coord2D(0, 1));

    public static final Map<Coord2D, Character> COORD_TO_DIRECTION_MAP = DIRECTION_TO_COORD_MAP.entrySet()
            .stream()
            .collect(Collectors.toMap(Map.Entry::getValue, Map.Entry::getKey));

    static Character coordToDirection(Coord2D delta) {
        return COORD_TO_DIRECTION_MAP.get(delta);
    }

    public void solve() {
        timeMarkers[0] = Instant.now().toEpochMilli();
        List<String> lines = readResoruceFile(2026, 12, false, 0);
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
            rooms.put(room.charAt(0), new WorkshopRoom(room.charAt(0), recursive, mundane));
        }
        return rooms;
    }

    public static Integer TOP_LEVEL = 9;
    public static Character TOP_LEVEL_ROOM = 'T';
    public static Coord2D INITIAL_START_LOCATION = new Coord2D(0,-1);

    Long solutionPart1(Map<Character, WorkshopRoom> rooms) {
        MemoizationKey startKey = new MemoizationKey(TOP_LEVEL_ROOM, TOP_LEVEL, INITIAL_START_LOCATION, 'R');
        List<ExitChildLeaveState> allExits = recursiveLevelWalkAllEntryPoints(rooms, startKey);

        WorkshopRoom topRoom = rooms.get(TOP_LEVEL_ROOM);
        int lastCol = (topRoom != null && topRoom.getGrid(TOP_LEVEL) != null)
                ? topRoom.getGrid(TOP_LEVEL)[0].length - 1
                : -1;

        List<ExitChildLeaveState> filteredExits = allExits.stream()
                .filter(e -> e.tuple() != null)
                .filter(e -> Character.valueOf('R').equals(e.tuple().direction())
                        || (e.tuple().outputCoordinate() != null && e.tuple().outputCoordinate().y == lastCol))
                .toList();
        return filteredExits.stream()
                .mapToLong(ExitChildLeaveState::steps)
                .min()
                .orElse(-1L);    }

    Long solutionPart2() {
        return 0L;
    }


    //---
    //--Recursive Level Walk
    //---
    //when we walk recursively, we are going to go each spot
    List<ExitChildLeaveState> recursiveLevelWalkAllEntryPoints(Map<Character, WorkshopRoom> rooms, MemoizationKey key) {
        if (nextStates.containsKey(key)) {
            return nextStates.get(key);
        }

        WorkshopRoom room = rooms.get(key.room);
        if (room == null) {
            List<ExitChildLeaveState> empty = List.of();
            nextStates.put(key, empty);
            return empty;
        }

        if (key.level == 0) {
            List<ExitChildLeaveState> exitStates = mundaneLevelWalk(rooms, key);
            nextStates.put(key, exitStates);
            return exitStates;
        }

        List<Coord2D> startCoordinates = key.inputCoordinate.equals(INITIAL_START_LOCATION)
                ? room.getLeftColumnOpenings(key.level)
                : List.of(key.inputCoordinate);

        Map<ExitChildTuple, Long> bestByTuple = new HashMap<>();

        for (Coord2D startCoord : startCoordinates) {
            MemoizationKey entryKey = new MemoizationKey(
                    key.room,
                    key.level,
                    startCoord,
                    key.direction
            );
            List<ExitChildLeaveState> exits = recursiveLevelWalkOneEntryPoint(rooms, entryKey, true);
            for (ExitChildLeaveState exit : exits) {
                if (exit == null || exit.steps() == null || exit.steps() < 0L) {
                    continue;
                }
                bestByTuple.merge(exit.tuple(), exit.steps(), Math::min);
            }
        }

        List<ExitChildLeaveState> aggregated = bestByTuple.entrySet().stream()
                .map(e -> new ExitChildLeaveState(e.getKey(), e.getValue()))
                .sorted(Comparator.comparingLong(ExitChildLeaveState::steps))
                .toList();

        nextStates.put(key, aggregated);
        return aggregated;
    }


    boolean notInThisRoom(char[][] grid, Coord2D nextLocation) {
        int topEdge = 0;
        int bottomEdge = grid.length - 1;
        int leftEdge = 0;
        int rightEdge = grid[0].length - 1;
        return (nextLocation.x < topEdge) || (nextLocation.x > bottomEdge) || (nextLocation.y < leftEdge) || (nextLocation.y > rightEdge);
    }

    Character directionTraveling(char[][] grid, Coord2D nextLocation) {
        int topEdge = 0;
        int bottomEdge = grid.length - 1;
        int leftEdge = 0;
        int rightEdge = grid[0].length - 1;
        if (nextLocation.x < topEdge) {
            return 'U';
        }
        if (nextLocation.x > bottomEdge) {
            return 'D';
        }
        if (nextLocation.y < leftEdge) {
            return 'L';
        }
        if (nextLocation.y > rightEdge) {
            return 'R';
        }
        return null;
    }

    //What are the exit conditions?
    //  Exit condition occur when the nextParentState has a location that is off this grid. So, if we are at Coord2d (0,0), if we go up, it will be (-1,0)
    //  so we need to pop up a level, move that state to the next up location (so if the parent was at (2,2); it will move to (1,2))
    //  Coord2D (0,0) can also go left, so we need to have that also.
    List<ExitChildLeaveState> recursiveLevelWalkOneEntryPoint(Map<Character, WorkshopRoom> rooms, MemoizationKey key, boolean initialStart) {
        WorkshopRoom room = rooms.get(key.room);
        if (nextStates.containsKey(key)) {
            return nextStates.get(key);
        }
        if (key.level == 0) {
            List<ExitChildLeaveState> exitStates = mundaneLevelWalk(rooms, key);
            nextStates.put(key, exitStates);
            return exitStates;
        }
        if (room == null) {
            List<ExitChildLeaveState> empty = List.of();
            nextStates.put(key, empty);
            return empty;
        }
        List<ExitChildLeaveState> childLeaveStates = new ArrayList<>();
        PriorityQueue<ParentState> queue = new PriorityQueue<>(500, Comparator.comparingLong(a -> a.steps));
        ParentState initialState = new ParentState(
                key.inputCoordinate,
                key.inputCoordinate,
                key.direction,
                0L
        );
        queue.add(initialState);

        Set<ParentState> visited = new HashSet<>();
        Map<ParentState, Long> bestStepsSeen = new HashMap<>();
        Map<ExitChildTuple, Long> bestExitSteps = new HashMap<>();
        char[][] grid = room.getRecursive();

        while (!queue.isEmpty()) {
            while (!queue.isEmpty()) {
                ParentState currentState = queue.poll();
//                Long prevBest = bestStepsSeen.get(currentState);
//                if (prevBest != null && currentState.steps >= prevBest) {
//                    continue;
//                }
//                bestStepsSeen.put(currentState, currentState.steps);

                Coord2D parentLocation = currentState.currentLocation;
                char childRoomName = getCharInRoom(grid, parentLocation.x, parentLocation.y);
                if (childRoomName == '#') {
                    continue;
                }

                Character moveDir = (currentState.nextChildDirection != null)
                        ? currentState.nextChildDirection
                        : key.direction;
                MemoizationKey childKey = new MemoizationKey(
                        childRoomName,
                        key.level - 1,
                        currentState.nextChildLocation,
                        moveDir
                );

                List<ExitChildLeaveState> childExits = recursiveLevelWalkOneEntryPoint(rooms, childKey, initialStart);
                for (ExitChildLeaveState childExit : childExits) {
                    Character exitDir = childExit.tuple().direction();
                    Coord2D exitDelta = DIRECTION_TO_COORD_MAP.get(exitDir);
                    if (exitDelta == null) {
                        continue;
                    }

                    Coord2D nextLocation = parentLocation.add(exitDelta);
                    long nextSteps = currentState.steps + childExit.steps();

                    if (notInThisRoom(grid, nextLocation)) {
                        Coord2D outDelta = nextLocation.add(parentLocation.multiply(-1));
                        Character outDir = coordToDirection(outDelta);
                        if (outDir == null) {
                            outDir = directionTraveling(grid, nextLocation);
                        }
                        ExitChildTuple tuple = new ExitChildTuple(nextLocation, outDir);
                        bestExitSteps.merge(tuple, nextSteps, Math::min);
                        continue;
                    }

                    Coord2D stepDelta = nextLocation.add(parentLocation.multiply(-1));
                    Character stepDir = coordToDirection(stepDelta);
                    if (stepDir == null) {
                        continue;
                    }

                    Coord2D nextChildEntry = mapExitToChildEntry(
                            rooms.get(getCharInRoom(grid, nextLocation.x, nextLocation.y)),
                            key.level - 1,
                            childExit.tuple().outputCoordinate(),
                            stepDir
                    );
                    ParentState nextParent = new ParentState(nextLocation, nextChildEntry, stepDir, nextSteps + 1L);
                    Long knownBest = bestStepsSeen.get(nextParent);
                    if (knownBest == null || nextSteps < knownBest) {
                        queue.add(nextParent);
                    }
                }
            }
        }

        List<ExitChildLeaveState> deduplicatedExits = bestExitSteps.entrySet().stream()
                .map(e -> new ExitChildLeaveState(e.getKey(), e.getValue()))
                .sorted(Comparator.comparingLong(ExitChildLeaveState::steps))
                .toList();

        nextStates.put(key, deduplicatedExits);
        return deduplicatedExits;    }

    Coord2D mapExitToChildEntry(WorkshopRoom childRoom,
                                int childLevel,
                                Coord2D candidateCoord,
                                char stepDir) {
        if (childRoom == null) {
            return candidateCoord;
        }
        char[][] grid = childRoom.getGrid(childLevel);
        if (grid == null || grid.length == 0 || grid[0].length == 0) {
            return candidateCoord;
        }

        int lastRow = grid.length - 1;
        int lastCol = grid[0].length - 1;

        int row = (candidateCoord != null) ? candidateCoord.x : 0;
        int col = (candidateCoord != null) ? candidateCoord.y : 0;

        Coord2D clamped = switch (stepDir) {
            case 'R' -> new Coord2D(clamp(row, 0, lastRow), 0);
            case 'L' -> new Coord2D(clamp(row, 0, lastRow), lastCol);
            case 'D' -> new Coord2D(0, clamp(col, 0, lastCol));
            case 'U' -> new Coord2D(lastRow, clamp(col, 0, lastCol));
            default -> candidateCoord;
        };

        if (childLevel == 0 && (clamped == null || getCharInRoom(grid, clamped.x, clamped.y) == '#')) {
            Coord2D fallback = fallbackEdgeOpening(childRoom, childLevel, stepDir, clamped);
            if (fallback != null) {
                return fallback;
            }
        }
        return clamped;
    }

    private Coord2D fallbackEdgeOpening(WorkshopRoom childRoom,
                                        int level,
                                        char stepDir,
                                        Coord2D clamped) {
        List<Coord2D> candidates = switch (stepDir) {
            case 'R' -> childRoom.getLeftColumnOpenings(level);
            case 'L' -> childRoom.getRightColumnOpenings(level);
            case 'D' -> childRoom.getTopRowOpenings(level);
            case 'U' -> childRoom.getBottomRowOpenings(level);
            default -> List.of();
        };
        if (candidates.isEmpty()) {
            return null;
        }
        if (clamped == null) {
            return candidates.get(0);
        }
        // Prefer the opening closest along the shared edge axis (row for L/R, col for U/D)
        return candidates.stream()
                .min(Comparator.comparingInt(p ->
                        (stepDir == 'R' || stepDir == 'L')
                                ? Math.abs(p.x - clamped.x)
                                : Math.abs(p.y - clamped.y)))
                .orElse(candidates.get(0));
    }

    private int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
    //-------
    //--Mundane Level Maze Walk
    //-------
    public record MundaneState(Coord2D location, long steps) {}

    List<ExitChildLeaveState> mundaneLevelWalk(Map<Character, WorkshopRoom> rooms, MemoizationKey key) {
        WorkshopRoom room = rooms.get(key.room);
        char[][] grid = room.getGrid(key.level);
        List<ExitChildLeaveState> exitStates = new ArrayList<>();
        if (room == null) {
            return exitStates;
        }
        List<Coord2D> startingPoints = switch (key.direction) {
            case 'D' -> room.getTopRowOpenings(0);
            case 'U' -> room.getBottomRowOpenings(0);
            case 'L' -> room.getRightColumnOpenings(0);
            case 'R' -> room.getLeftColumnOpenings(0);
            default -> throw new IllegalStateException("Unexpected value: " + key.direction);
        };
        List<Coord2D> endingPoints = new ArrayList<>();
        endingPoints.addAll(room.getTopRowOpenings(0));
        endingPoints.addAll(room.getBottomRowOpenings(0));
        endingPoints.addAll(room.getLeftColumnOpenings(0));
        endingPoints.addAll(room.getRightColumnOpenings(0));
        endingPoints.remove(key.inputCoordinate());
        if (startingPoints.isEmpty() || endingPoints.isEmpty()) {
            return exitStates;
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
                exitStates.add(new ExitChildLeaveState(createMundaneTuple(room, state.location), state.steps));
                endingPoints.remove(state.location);
            }
            visited.add(state.location);
            List<Coord2D> neighbors = DIRECTION_TO_COORD_MAP.values().stream().map(d -> d.add(state.location))
                    .filter(p -> !visited.contains(p))
                    .toList();
            for (Coord2D neighbor : neighbors) {
                char value = getCharInRoom(grid, neighbor.x, neighbor.y);
                if (value != '#') {
                    queue.add(new MundaneState(neighbor, state.steps + 1));
                }
            }
        }
        return exitStates.stream().filter(e -> e.steps > 0).collect(Collectors.toList());
    }

    ExitChildTuple createMundaneTuple(WorkshopRoom room, Coord2D location) {
        if (room.getTopRowOpenings(0).contains(location)) {
            return new ExitChildTuple(location, 'U');
        } else if (room.getBottomRowOpenings(0).contains(location)) {
            return new ExitChildTuple(location, 'D');
        } else if (room.getLeftColumnOpenings(0).contains(location)) {
            return new ExitChildTuple(location, 'L');
        } else if (room.getRightColumnOpenings(0).contains(location)) {
            return new ExitChildTuple(location, 'R');
        }
        return new ExitChildTuple(location, 'X');
    }

    // ----
    // Basic Get grid checker
    //----
    Character getCharInRoom(char[][] grid, int x, int y) {
        if ((x < 0) || (x >= grid.length) || (y < 0) || (y >= grid[0].length)) {
            return '#';
        }
        return grid[x][y];
    }
}
