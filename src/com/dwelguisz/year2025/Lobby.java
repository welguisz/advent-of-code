package com.dwelguisz.year2025;

import com.dwelguisz.base.AoCDay;

import java.time.Instant;

import java.util.Arrays;

import java.util.List;

import java.util.stream.Collectors;


public class Lobby extends AoCDay {
    public void solve() {
        timeMarkers[0] = Instant.now().toEpochMilli();
        List<String> lines = readResoruceFile(2025, 3, false, 0);
        timeMarkers[1] = Instant.now().toEpochMilli();
        part1Answer = solutionPart1(lines, 2);
        timeMarkers[2] = Instant.now().toEpochMilli();
        part2Answer = solutionPart1(lines, 12);
        timeMarkers[3] = Instant.now().toEpochMilli();
        printExplanation = true;
        documentation();
    }


    public long solutionPart1(List<String> lines, final Integer battery_size) {
        return lines.stream().map(l -> getJolts(l, battery_size)).reduce(0L, Long::sum);
    }

    long getJolts(String line, int size) {
        List<Integer> values = Arrays.stream(line.split("")).mapToInt(Integer::parseInt).boxed().collect(Collectors.toList());
        int position = 0;
        long value = 0;
        for (int i = size-1; i >= 0; i--) {
            value *= 10;
            int maxValue = values.subList(position, values.size() - i).stream().mapToInt(Integer::intValue).max().getAsInt();
            value += maxValue;
            position = values.subList(position, values.size() - i).indexOf(maxValue) + position + 1;
        }
        return value;
    }

    void documentation() {
        puzzleName = "Lobby";
        difficultLevel = "2 out of 10";
        inputDescription = "lines of digits, where each line is a bank of batteries";
        skills = List.of("Greedy algorithm");
        setup = """
## Parsing
No parsing is needed. Each line is a bank and each digit is the joltage of one battery.

## General approach to both parts
We need to turn on a fixed number of batteries in each bank to make the largest number. The batteries have to stay in order.
Both parts use the same method with a different number of batteries.

A number is larger when its first digit is larger, so we can be greedy. For each digit:

1. Find the largest digit that still leaves enough batteries for the rest of the number.
2. If there is a tie, use the first one, since that leaves the most choices for later.
3. Start the next search right after that position.

```java
        for (int i = size-1; i >= 0; i--) {
            value *= 10;
            int maxValue = values.subList(position, values.size() - i).stream().mapToInt(Integer::intValue).max().getAsInt();
            value += maxValue;
            position = values.subList(position, values.size() - i).indexOf(maxValue) + position + 1;
        }
```
""";
        part1Solution = """
For part 1, call the method with 2 batteries and add up the values for all of the banks.
""";
        part2Solution = """
For part 2, call the same method with 12 batteries. The number has 12 digits, so the value has to be a `long`.
""";
    }
}
