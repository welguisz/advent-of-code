package com.dwelguisz.year2024;

import com.dwelguisz.base.AoCDay;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class LANParty extends AoCDay {

    Map<String, List<String>> networks;
    Map<String, Set<String>> networkSets;
    List<List<String>> possibleLAN;

    public void solve() {
        timeMarkers[0] = Instant.now().toEpochMilli();
        List<String> lines = readResoruceFile(2024, 23, false, 0);
        createNetworks(lines);
        timeMarkers[1] = Instant.now().toEpochMilli();
        part1Answer = solutionPart1();
        timeMarkers[2] = Instant.now().toEpochMilli();
        part2Answer = solutionPart2();
        timeMarkers[3] = Instant.now().toEpochMilli();
        printExplanation = true;
        documentation();
    }

    void createNetworks(List<String> lines) {
        networks = new HashMap<>();
        networkSets = new HashMap<>();
        possibleLAN = new ArrayList<>();
        for (String line : lines) {
            String[] computers = line.split("-");
            String src = computers[0];
            String dst = computers[1];
            networks.computeIfAbsent(src, k -> new ArrayList<>()).add(dst);
            networkSets.computeIfAbsent(src, k -> new HashSet<>()).add(dst);
            networks.computeIfAbsent(dst, k -> new ArrayList<>()).add(src);
            networkSets.computeIfAbsent(dst, k -> new HashSet<>()).add(src);
            networks.get(src).stream().filter(l -> networks.get(dst).contains(l)).forEach(l -> possibleLAN.add(List.of(src, dst, l)));
        }
    }

    long solutionPart1() {
        return possibleLAN.stream().filter(lans -> lans.stream().anyMatch(l -> l.startsWith("t"))).count();
    }

    List<String> buildClique(List<String> subClique, Map<String, List<String>> networks, Map<String, Set<String>> networkSets) {
        List<String> newClique = new ArrayList<>(subClique);
        String node = newClique.get(0);
        for (String connection : networks.get(node)) {
            boolean foundInSubClique = false;
            for (String checkNode : subClique) {
                if (!networkSets.get(checkNode).contains(connection)) {
                    foundInSubClique = true;
                    break;
                }
            }
            if (!foundInSubClique) {
                newClique.add(connection);
                break;
            }
        }
        if (newClique.size() > subClique.size()) {
            return buildClique(newClique, networks, networkSets);
        }
        return newClique;
    }

    String solutionPart2() {
        Set<String> reviewedNode = new HashSet<>();
        List<String> largestClique = new ArrayList<>();
        for (List<String> grouping : possibleLAN) {
            if (reviewedNode.contains(grouping.get(0))) {
                continue;
            }
            List<String> clique = buildClique(grouping, networks, networkSets);
            for (String host : clique) {
                reviewedNode.add(host);
            }
            if (largestClique.size() < clique.size()) {
                largestClique = clique;
            }
        }
        return largestClique.stream().sorted().collect(Collectors.joining(","));
    }

    void documentation() {
        puzzleName = "LAN Party";
        difficultLevel = "5 out of 10";
        inputDescription = "lines with two computers that are connected, like `kh-tc`";
        skills = List.of("Graphs", "Cliques", "Sets");
        setup = """
## Parsing
For each connection, add each computer to the other one's list. After that, any computer that is connected to both of them makes a group of three. These groups are
saved while parsing.
""";
        part1Solution = """
For part 1, count the groups of three where at least one computer starts with `t`.
""";
        part2Solution = """
For part 2, find the largest group where every computer is connected to all of the others. This is called a clique.

1. Start with one of the groups of three from the parsing.
2. Find a computer that is connected to everyone in the group and add it.
3. Keep going until no more computers can be added.

Computers that are already in a group are not used to start a new one. This always takes the first computer that fits and never goes back, so
it might not find the largest group for every input, but it works for mine.

The answer is the names of the computers in order, joined with commas.
""";
    }
}
