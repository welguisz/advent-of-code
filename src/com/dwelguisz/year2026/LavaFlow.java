package com.dwelguisz.year2026;

import com.dwelguisz.base.AoCDay;
import com.dwelguisz.utilities.Coord2D;
import lombok.Value;
import org.apache.commons.lang3.tuple.Pair;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LavaFlow extends AoCDay {
    Map<String, Coord2D> knownLocations;
    Map<String, List<LavaLocation>> extendedStuff;
    static final String ORIGIN = "@origin";
    Map<String, String> parent = new HashMap<>();
    Map<String, Coord2D> offset = new HashMap<>();

    public void solve() {
        timeMarkers[0] = Instant.now().toEpochMilli();
        List<String> lines = readResoruceFile(2026, 7, false, 0);
        List<LavaLocation> values = parseLines(lines);
        timeMarkers[1] = Instant.now().toEpochMilli();
        part1Answer = solutionPart1(values);
        timeMarkers[2] = Instant.now().toEpochMilli();
        part2Answer = solutionPart2(values);
        timeMarkers[3] = Instant.now().toEpochMilli();
        printExplanation = true;
        documentation();
    }

    @Value
    public class LavaLocation {
        String name;
        Coord2D location;
        Pair<String, String> between;
        Pair<Coord2D, String> from;
        Pair<String, String> endpoint;
    }

    List<LavaLocation> parseLines(List<String> lines) {
        knownLocations = new HashMap<>();
        extendedStuff = new HashMap<>();
        List<LavaLocation> locations = new ArrayList<>();
        for(String line : lines) {
            String[] parts = line.split(" ");
            String name = parts[0];
            Coord2D parseItem;
            String location1;
            String location2;
            if (parts[2].equals("at")) {
                String[] coords = parts[3].split(",");
                parseItem = new Coord2D(Integer.parseInt(coords[0]), Integer.parseInt(coords[1]));
                LavaLocation lavaLocation = new LavaLocation(name, parseItem, null, null, null);
                locations.add(lavaLocation);
                knownLocations.put(name, parseItem);
                extendedStuff.computeIfAbsent(name, k -> new ArrayList<>()).add(lavaLocation);
            } else if (parts[2].equals("between")) {
                location1 = parts[3];
                location2 = parts[5];
                LavaLocation lavaLocation = new LavaLocation(name, null, Pair.of(location1, location2), null, null);
                LavaLocation lavaLocation1 = new LavaLocation(location1, null, null, null, Pair.of(name, location2));
                LavaLocation lavaLocation2 = new LavaLocation(location2, null, null, null, Pair.of(name, location1));
                locations.addAll(List.of(lavaLocation, lavaLocation1, lavaLocation2));
                extendedStuff.computeIfAbsent(name, k -> new ArrayList<>()).add(lavaLocation);
                extendedStuff.computeIfAbsent(location1, k -> new ArrayList<>()).add(lavaLocation1);
                extendedStuff.computeIfAbsent(location2, k -> new ArrayList<>()).add(lavaLocation2);
            } else if (parts[3].equals("from")) {
                String[] coords = parts[2].split(",");
                parseItem = new Coord2D(Integer.parseInt(coords[0]), Integer.parseInt(coords[1]));
                Coord2D diffParseItem = parseItem.multiply(-1);
                location1 = parts[4];
                LavaLocation lavaLocation = new LavaLocation(name, null, null, Pair.of(parseItem, location1), null);
                LavaLocation lavaLocation1 = new LavaLocation(location1, null, null, Pair.of(diffParseItem, name), null);
                locations.addAll(List.of(lavaLocation, lavaLocation1));
                extendedStuff.computeIfAbsent(name, k -> new ArrayList<>()).add(lavaLocation);
                extendedStuff.computeIfAbsent(location1, k -> new ArrayList<>()).add(lavaLocation1);
            }
        }
        return locations;
    }

    Coord2D solutionPart1(List<LavaLocation> values) {
        findItems(values, "SHOVEL");
        return knownLocations.get("SHOVEL");
    }

    public void findItems(List<LavaLocation> values, String node) {
        int locationCount = knownLocations.size();
        int previousLocationCount = knownLocations.size() - 1;
        while (!knownLocations.containsKey(node) && previousLocationCount < locationCount) {
            previousLocationCount = locationCount;
            for (LavaLocation location : values) {
                if (knownLocations.containsKey(location.name)) {
                    continue;
                }
                if(location.between != null) {
                    if (knownLocations.containsKey(location.between.getLeft()) && knownLocations.containsKey(location.between.getRight())) {
                        Coord2D loc1 = knownLocations.get(location.between.getRight());
                        Coord2D loc2 = knownLocations.get(location.between.getLeft());
                        Coord2D diff = loc2.add(loc1.multiply(-1));
                        Coord2D halfway = new Coord2D(diff.x/2, diff.y/2);
                        Coord2D loc = loc1.add(halfway);
                        knownLocations.put(location.name, loc);
                    }
                }
                if (location.from != null) {
                    if (knownLocations.containsKey(location.from.getRight())) {
                        Coord2D loc1 = knownLocations.get(location.from.getRight());
                        Coord2D loc = loc1.add(location.from.getLeft());
                        knownLocations.put(location.name, loc);
                    }
                }
            }
            locationCount = knownLocations.size();
        }
    }

    String find(String name) {
        String p = parent.get(name);
        if (p == null) {
            parent.put(name, name);
            offset.put(name, new Coord2D(0,0));
            return name;
        }
        if (p.equals(name)) return name;
        String root = find(p);
        if (!root.equals(p)) {
            offset.put(name, offset.get(name).add(offset.get(p)));
            parent.put(name, root);
        }
        return root;
    }

    void join(String name, String base, Coord2D delta) {
        String rootA = find(name);
        String rootB = find(base);
        parent.put(rootA, rootB);
        offset.put(rootA, offset.get(base).add(delta).add(offset.get(name).multiply(-1)));
    }

    Coord2D solutionPart2(List<LavaLocation> values) {
        parent.clear();
        offset.clear();
        for (LavaLocation item : values) {
            if (item.location != null) {
                join(item.name, ORIGIN, item.location);
            } else if (item.from != null) {
                join(item.name, item.from.getRight(), item.from.getLeft());
            }
        }
        List<Day07SolverHelper.LinearEquation> xEqs = new ArrayList<>();
        List<Day07SolverHelper.LinearEquation> yEqs = new ArrayList<>();

        String originRoot = find(ORIGIN);
        Coord2D originOffset = offset.get(ORIGIN);
        xEqs.add(Day07SolverHelper.LinearEquation.anchor(originRoot, -originOffset.x));
        yEqs.add(Day07SolverHelper.LinearEquation.anchor(originRoot, -originOffset.y));

        for (LavaLocation item : values) {
            if (item.between == null) continue;
            String a = item.between.getLeft();
            String b = item.between.getRight();
            String rootMid = find(item.name);
            String rootA = find(a);
            String rootB = find(b);
            Coord2D known = offset.get(a).add(offset.get(b)).add(offset.get(item.name).multiply(-2));
            var terms = Day07SolverHelper.LinearEquation.midpoint(rootMid, rootA, rootB).terms();
            xEqs.add(new Day07SolverHelper.LinearEquation(terms, known.x));
            yEqs.add(new Day07SolverHelper.LinearEquation(terms, known.y));
        }

        String target = find("X");
        int x = Day07SolverHelper.solveForVariable(xEqs, target).exactBigInteger().intValueExact();
        int y = Day07SolverHelper.solveForVariable(yEqs, target).exactBigInteger().intValueExact();
        return new Coord2D(x,y).add(offset.get("X"));
    }

    void documentation() {
        puzzleName = "Lava Flow";
        difficultLevel = "5 out of 10";
        inputDescription = "lines that describe where a location is, either exactly or compared to other locations";
        skills = List.of("Systems of equations", "Gaussian elimination", "Union-Find", "Fractions");
        setup = """
## Parsing
There are three types of lines:

* `A is at 10606,13707`: an exact location
* `B is +17,-161 from A`: an offset from another location
* `D is between E and B`: the midpoint of two other locations
""";
        part1Solution = """
For part 1, keep going through the list and fill in every location that can be worked out from the locations
that we already know. Stop when `SHOVEL` is known.
""";
        part2Solution = """
### My original solution
For part 2, `X` cannot be found by filling in one location at a time. It comes down to a system of equations. Each line
is one equation for x and one for y:

* `A is at 5,7` becomes `A = 5`
* `B is +17,-161 from A` becomes `B - A = 17`
* `D is between E and B` becomes `2D - E - B = 0`

I could have used Z3, but decided to solve it without it. `RationalLinearSolver` does Gaussian elimination with
exact fractions, so there are no rounding problems. This took 338 ms.

### What Claude helped with
The matrix was over 1,100 rows and almost all of it was zeros. Claude suggested two changes:

* **Skip the zeros.** Each equation has at most 3 variables, but the solver was doing `BigInteger` math on every
  column. Checking `isZero()` first took part 2 down to 125 ms.
* **Group the offsets (Union-Find).** If B is a fixed offset from A, then the two move together and there is no need for
  an equation. Each location keeps its offset from the root of its group. The exact locations work the same way, as an
  offset from a made up location at 0,0.

```java
        for (LavaLocation item : values) {
            if (item.location != null) {
                join(item.name, ORIGIN, item.location);
            } else if (item.from != null) {
                join(item.name, item.from.getRight(), item.from.getLeft());
            }
        }
```

After that, only the 359 `between` lines are left for the solver. The solver finds the root of the group that has `X`,
so the offset of `X` has to be added at the end. It now runs in about 45 ms.
""";
    }
}
