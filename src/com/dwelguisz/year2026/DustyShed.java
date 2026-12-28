package com.dwelguisz.year2026;

import com.dwelguisz.base.AoCDay;
import com.dwelguisz.utilities.Coord2D;
import org.apache.commons.lang3.tuple.ImmutablePair;
import org.apache.commons.lang3.tuple.Pair;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class DustyShed extends AoCDay {
    public void solve() {
        timeMarkers[0] = Instant.now().toEpochMilli();
        List<String> lines = readResoruceFile(2026, 1, false, 0);
        List<Long> values = parseLines(lines);
        timeMarkers[1] = Instant.now().toEpochMilli();
        part1Answer = solutionPart1(values, 1);
        timeMarkers[2] = Instant.now().toEpochMilli();
        part2Answer = solutionPart2(values);
        timeMarkers[3] = Instant.now().toEpochMilli();
        printExplanation = true;
        documentation();
    }

    List<Long> parseLines(List<String> lines) {
        return lines.stream().map(Long::parseLong).collect(Collectors.toList());
    }

    Long solutionPart1(List<Long> values, Integer multiplier) {
        Map<Long, Long> countingDigits = values.stream().collect(Collectors.groupingBy(Long::valueOf, Collectors.counting()));
        PriorityQueue<Pair<Long,Long>> queue = new PriorityQueue<>((o1, o2) -> multiplier * Long.compare(o2.getRight(), o1.getRight()));
        countingDigits.forEach((k,v) -> queue.add(new ImmutablePair<>(k, v)));

        List<Long> top3 = IntStream.range(0,3).mapToObj(i -> queue.poll().getLeft()).collect(Collectors.toList());
        return top3.stream().reduce(1L, (a,b) -> a*b);
    }

    Long solutionPart2(List<Long> values) {
        return solutionPart1(values, -1);
    }

    void documentation() {
        puzzleName = "Dusty Shed";
        difficultLevel = "1 out of 10";
        inputDescription = "list of numbers, one per line";
        skills = List.of("Counting", "groupingBy", "PriorityQueue");
        setup = """
## Parsing
Each line is a number, so parsing is just `Long.parseLong` on every line.

## General approach to both parts
Count how many times each number appears, put the counts in a PriorityQueue, and multiply the
first three numbers that come out. The only difference between the two parts is the sort order,
so I pass in a multiplier that flips the comparator.
""";
        part1Solution = """
For part 1, use a multiplier of 1 so that the most common numbers come out first.

```java
        Map<Long, Long> countingDigits = values.stream().collect(Collectors.groupingBy(Long::valueOf, Collectors.counting()));
        PriorityQueue<Pair<Long,Long>> queue = new PriorityQueue<>((o1, o2) -> multiplier * Long.compare(o2.getRight(), o1.getRight()));
        countingDigits.forEach((k,v) -> queue.add(new ImmutablePair<>(k, v)));

        List<Long> top3 = IntStream.range(0,3).mapToObj(i -> queue.poll().getLeft()).collect(Collectors.toList());
        return top3.stream().reduce(1L, (a,b) -> a*b);
```
""";
        part2Solution = """
For part 2, use a multiplier of -1 so that the least common numbers come out first.

```java
        return solutionPart1(values, -1);
```
""";
    }
}
