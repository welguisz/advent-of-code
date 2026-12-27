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
}
