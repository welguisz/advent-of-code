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
        int count = 0;
        while (!knownLocations.containsKey(node)) {
            count++;
            if (count % 100 == 0) {
                System.out.println("Running through the locations at count " + count + ". Known locations.size(): " + knownLocations.size());
            }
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
        }
        System.out.println("Found " + node + " at " + knownLocations.get(node));
    }

    Coord2D solutionPart2(List<LavaLocation> values) {
        return new Coord2D(0, 0);
    }


}
