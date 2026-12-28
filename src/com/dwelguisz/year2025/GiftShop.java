package com.dwelguisz.year2025;

import com.dwelguisz.base.AoCDay;
import org.apache.commons.lang3.tuple.Pair;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class GiftShop extends AoCDay {
    public void solve() {
        timeMarkers[0] = Instant.now().toEpochMilli();
        List<String> lines = readResoruceFile(2025, 2, false, 0);
        List<Pair<Long,Long>> values = parseLines(lines);
        timeMarkers[1] = Instant.now().toEpochMilli();
        part1Answer = solutionPart1(values);
        timeMarkers[2] = Instant.now().toEpochMilli();
        part2Answer = solutionPart2(values);
        timeMarkers[3] = Instant.now().toEpochMilli();
        printExplanation = true;
        documentation();
    }

    List<Pair<Long,Long>> parseLines(List<String> lines) {
        List<Pair<Long,Long>> values = new ArrayList<>();
        List<String> items = List.of(lines.get(0).split(","));
        for(String item : items) {
            String[] coords = item.split("-");
            values.add(Pair.of(Long.parseLong(coords[0]), Long.parseLong(coords[1])));
        }
        return values;
    }

    void addRepeats(long low, long high, int times, Set<Long> found) {
        for (long size = 10; ; size *= 10) {
            long multiplier = 0;
            for (int i = 0; i < times; i++) {
                multiplier = multiplier * size + 1;
            }
            long smallest = size/10;
            if (smallest * multiplier > high) return;
            long first = Math.max(smallest, (low + multiplier - 1) / multiplier);
            long last = Math.min(size -1, high / multiplier);
            for (long block = first; block <= last; block++) {
                found.add(block * multiplier);
            }
        }
    }

    public long solutionPart1(List<Pair<Long,Long>> values) {
        long answer = 0L;
        for (Pair<Long,Long> range : values) {
            Set<Long> found = new HashSet<>();
            addRepeats(range.getLeft(), range.getRight(), 2, found);
            for (long number: found) answer += number;
        }
        return answer;
    }

    public long solutionPart2(List<Pair<Long,Long>> values) {
        long answer = 0L;
        for (Pair<Long,Long> range : values) {
            Set<Long> found = new HashSet<>();
            int digits = Long.toString(range.getRight()).length();
            for (int times = 2; times <= digits; times++) {
                addRepeats(range.getLeft(), range.getRight(), times, found);
            }
            for (long number: found) answer += number;
        }
        return answer;
    }

    void documentation() {
        puzzleName = "Gift Shop";
        difficultLevel = "2 out of 10";
        inputDescription = "one line of comma-separated ranges of product IDs";
        skills = List.of("Number patterns", "Integer division", "Sets");
        setup = """
## Parsing
Split the line on `,` and then split each range on `-`. Each range becomes a pair of longs.

## General approach to both parts
An ID is invalid if it is a block of digits that repeats. The answer is the sum of all of the invalid IDs in the ranges.
""";
        part1Solution = """
For part 1, an ID is invalid if a block of digits is repeated exactly twice, like `4747`.

### My original solution
Go through every number in every range, turn it into a string and check if the first half is equal to the second half.
The ranges have about 1.9 million numbers, so this took 85 ms.

### What Claude helped with
Claude suggested building the invalid IDs instead of searching for them. A repeating number is a block times a multiplier:

* `4747 = 47 * 101`
* `474747 = 47 * 10101`

Dividing the ends of the range by the multiplier tells us which blocks are inside the range. The low end has to be rounded up.

```java
            long first = Math.max(smallest, (low + multiplier - 1) / multiplier);
            long last = Math.min(size -1, high / multiplier);
            for (long block = first; block <= last; block++) {
                found.add(block * multiplier);
            }
```

It now runs in less than 1 ms.
""";
        part2Solution = """
For part 2, the block can be repeated two or more times.

### My original solution
For every number, try each block size that divides the length evenly, repeat the block and compare it with the number. This took 212 ms.

### What Claude helped with
Use the same `addRepeats` method as part 1, but call it for 2 repeats, 3 repeats, and so on up to the number of digits.

Some numbers can be built in more than one way. `222222` is `2` six times, `22` three times and `222` two times.
Keeping the numbers in a set makes sure that each one is only counted once.

It now runs in about 1 ms.
""";
    }
}
