package com.dwelguisz.year2024;

import com.dwelguisz.base.AoCDay;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class HistorianHysteria extends AoCDay {
    public void solve() {
        timeMarkers[0] = Instant.now().toEpochMilli();
        List<String> lines = readResoruceFile(2024, 1, false, 0);
        List<Integer> left = createPairs(lines, 0);
        List<Integer> right = createPairs(lines, 1);
        timeMarkers[1] = Instant.now().toEpochMilli();
        part1Answer = solutionPart1(left, right);
        timeMarkers[2] = Instant.now().toEpochMilli();
        part2Answer = solutionPart2(left, right);
        timeMarkers[3] = Instant.now().toEpochMilli();
        printExplanation = true;
        documentation();
    }

    List<Integer> createPairs(List<String> lines, int index) {
        return lines.stream().map(l -> split(l, index)).collect(Collectors.toList());
    }

    Integer split(String line, int index) {
        String[] sp = line.split("\\s+");
        return Integer.parseInt(sp[index]);
    }

    public long solutionPart1(List<Integer> left, List<Integer> right) {
        List<Integer> leftSorted = left.stream().sorted().toList();
        List<Integer> rightSorted = right.stream().sorted().toList();
        long sum = 0L;
        for (int i = 0; i < leftSorted.size(); i++) {
            sum += Math.abs(leftSorted.get(i) - rightSorted.get(i));
        }
        return sum;
    }

    public long solutionPart2(List<Integer> left, List<Integer> right) {
        Map<Integer, Long> counter = right.stream().collect(Collectors.groupingBy(key -> key, Collectors.counting()));
        return left.stream().map(l -> l * counter.getOrDefault(l, 0L)).mapToLong(l -> l).sum();
    }

    void documentation() {
        puzzleName = "Historian Hysteria";
        difficultLevel = "1 out of 10";
        inputDescription = "lines with two numbers separated by spaces";
        skills = List.of("Sorting", "Counting");
        setup = """
## Parsing
Split each line on the spaces. The first numbers go in the left list and the second numbers go in the right list.
""";
        part1Solution = """
For part 1, sort both lists. Then add up the differences between the numbers that are in the same position.
""";
        part2Solution = """
For part 2, each number on the left is multiplied by how many times it is in the right list. Count the numbers in the right
list once and keep the counts in a map, so each number on the left is only one lookup.

```java
        Map<Integer, Long> counter = right.stream().collect(Collectors.groupingBy(key -> key, Collectors.counting()));
        return left.stream().map(l -> l * counter.getOrDefault(l, 0L)).mapToLong(l -> l).sum();
```
""";
    }
}
