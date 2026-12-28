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
    Map<Character, WorkshopRoom> rooms;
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
        documentation();
    }

    Map<Character, WorkshopRoom> parseLines(List<String> lines) {
        rooms = new HashMap<>();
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

    long[][][][] doorCosts;  //[level][room][in] -> cost to each of the 4 doors

    long[] doorCost(char room, int level, int in) {
        long[] cost = doorCosts[level][room][in];
        if (cost == null) {
            cost = (level == 0) ? mundaneCost(room, in) : recursiveCost(room, level, in);
            doorCosts[level][room][in] = cost;
        }
        return cost;
    }

    static final long NO_PATH = Long.MAX_VALUE / 8;
    static int[] ROW_STEP = {-1, 1, 0, 0};
    static int[] COL_STEP = {0, 0, -1, 1};

    long[] walk(char[][] grid, int level, int[] starts) {
        int n = grid.length;
        int states = n * n * 4;
        long[] enter = new long[states];
        long[] leave = new long[states];
        Arrays.fill(enter, NO_PATH);
        Arrays.fill(leave, NO_PATH);
        PriorityQueue<Long> queue = new PriorityQueue<>();
        for (int start : starts) {
            enter[start] = 0;
            queue.add((long) start);
        }
        while(!queue.isEmpty()) {
            long packed = queue.poll();
            int state = (int) (packed % states);
            long steps = packed / states;
            if (steps > enter[state]) continue;
            int cell = state / 4;
            int in = state % 4;
            int row = cell / n;
            int col = cell % n;
            long[] cost = doorCost(grid[row][col], level - 1, in);
            for (int d = 0; d < 4; d++) {
                if (cost[d] == NO_PATH) continue;
                long total = steps + cost[d];
                leave[cell * 4 + d] = Math.min(leave[cell * 4 + d], total);
                int r = row + ROW_STEP[d];
                int c = col + COL_STEP[d];
                if (r < 0 || c < 0 || r >= n || c >= n) continue;
                int next = (r * n + c) * 4 + (d ^ 1);
                if (total + 1 < enter[next]) {
                    enter[next] = total + 1;
                    queue.add((total + 1) * states + next);
                }
            }
        }
        return leave;
    }

    //cost[0] -> up; cost[1] -> down cost[2] -> left; cost[3] -> right
    //in is the door that comes up. Same as the cost.
    static int doorCell(int n, int door) {
        int mid = n / 2;
        return switch (door) {
            case 0 -> mid;
            case 1 -> (n - 1) * n + mid;
            case 2 -> mid * n;
            default -> mid * n + n - 1;
        };
    }
    long[] mundaneCost(char roomChar, int in) {
        WorkshopRoom room = rooms.get(roomChar);
        char[][] grid = room.getGrid(0);
        int n = grid.length;
        int states = n * n * 4;
        int[] steps_numbers = {-n, n, -1, +1};
        long[] cost = new long[4];
        Arrays.fill(cost, NO_PATH);
        List<Coord2D> starts = switch (in) {
            case 0 -> room.getTopRowOpenings(0);
            case 1 -> room.getBottomRowOpenings(0);
            case 2 -> room.getLeftColumnOpenings(0);
            case 3 -> room.getRightColumnOpenings(0);
            default -> throw new IllegalStateException("in is not an allowed number");
        };
        PriorityQueue<Long> queue = new PriorityQueue<>();
        queue.add((long) doorCell(n, in));
        List<Coord2D> ends = new ArrayList<>();
        ends.addAll(room.getTopRowOpenings(0));
        ends.addAll(room.getBottomRowOpenings(0));
        ends.addAll(room.getLeftColumnOpenings(0));
        ends.addAll(room.getRightColumnOpenings(0));
        ends.removeAll(starts);
        long[] endState = new long[4];
        Arrays.fill(endState, NO_PATH);
        for (Coord2D end : ends) {
            Long state = ((long) end.x * n + end.y);
            if (room.getTopRowOpenings(0).contains(end)) {
                endState[0] = state;
            }
            if (room.getBottomRowOpenings(0).contains(end)) {
                endState[1] = state;
            }
            if (room.getLeftColumnOpenings(0).contains(end)) {
                endState[2] = state;
            }
            if (room.getRightColumnOpenings(0).contains(end)) {
                endState[3] = state;
            }
        }
        Set<Integer> visited = new HashSet<>();
        while (!queue.isEmpty()) {
            long current = queue.poll();
            int steps = (int) current / states;
            int state = (int) current % states;
            if (visited.contains(state)) {
                continue;
            }
            visited.add(state);
            for (int i = 0; i < endState.length; i++) {
                if (endState[i] == state && cost[i] == NO_PATH) {
                    cost[i] = steps;
                }
            }
            for (int d = 0; d < 4; d++) {
                int row = state / n + ROW_STEP[d];
                int col = state % n + COL_STEP[d];
                if (row < 0 || col < 0 || row >= n || col >= n || grid[row][col] == '#') {
                    continue;
                }
                int next = row * n + col;
                if (!visited.contains(next)) {
                    queue.add((long) (steps + 1) * states + next);
                }
            }
        }
        return cost;
    }

    long[] recursiveCost(char roomChar, int level, int in) {
        char[][] grid = rooms.get(roomChar).getRecursive();
        int n = grid.length;
        int [] starts = {doorCell(n, in) * 4+ in};
        long[] leave = walk(grid, level, starts);
        long[] cost = new long[4];
        for (int d = 0; d < 4; d++) {
            cost[d] = (d == in) ? NO_PATH : leave[doorCell(n, d) * 4 + d];
        }
        return cost;
    }

    Long solutionPart1(Map<Character, WorkshopRoom> rooms) {
        doorCosts = new long[TOP_LEVEL][128][4][];
        char[][] grid = rooms.get(TOP_LEVEL_ROOM).getRecursive();
        int n = grid.length;
        int[] starts = new int[n];
        for (int r = 0; r < n; r++) {
            starts[r] = r * n * 4 + 2;
        }
        long[] leave = walk(grid, TOP_LEVEL, starts);
        long best = NO_PATH;
        for (int r = 0; r < n; r++) {
            best = Math.min(best, leave[(r*n + n - 1) * 4 + 3]);
        }
        return best == NO_PATH ? -1L : best;
    }

    Long solutionPart2() {
        return 0L;
    }

    void documentation() {
        puzzleName = "Unfathomable Workshop";
        difficultLevel = "7 out of 10";
        inputDescription = "36 rooms, each with a grid of room names (recursive) and a maze (mundane)";
        skills = List.of("Recursion", "Memoization", "Dijkstra", "Breadth First Search");
        setup = """
## Parsing
The rooms are separated by two blank lines. Each room has a name, a recursive grid and a mundane grid.

## How the rooms work
At level 0, a room is a normal maze. At any higher level, every cell in the room is another room that is one level
lower. We start in room `T` at level 9, enter from the left side, and need the least number of steps to leave from the right side.
""";
        part1Solution = """
### My original solution
The same rooms show up many times at each level, so I used memoization. If we enter room `T` at level 3 at (0,3), the result is saved.
The next time we enter room `T` at level 3 at (0,3), we already have the answer.

```java
    public record MemoizationKey(char room, int level, Coord2D inputCoordinate, char direction) {}
```

Each saved result was a list of the ways out of the room and the number of steps for each one. This took 132 ms.

### What Claude helped with
The memoization stayed, but Claude noticed that every room has exactly four doors, one in the middle of each side. So a room at
a given level is just a small table with the cost from each door to the other doors.

```java
    long[] doorCost(char room, int level, int in) {
        long[] cost = doorCosts[level][room][in];
        if (cost == null) {
            cost = (level == 0) ? mundaneCost(room, in) : recursiveCost(room, level, in);
            doorCosts[level][room][in] = cost;
        }
        return cost;
    }
```

The doors are numbered up, down, left, right, so `d ^ 1` is the opposite door. Leaving a room by the right door means entering the next
one by the left door. The search looks at about the same number of states as before, but each state is now an `int` instead of
several objects, and most of the code for the edges of the rooms is gone.

It now runs in about 35 ms.
""";
        part2Solution = """
There is no code for part 2. `solutionPart2` only returns 0.
""";
    }
}
