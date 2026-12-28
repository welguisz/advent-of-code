package com.dwelguisz.year2025;

import com.dwelguisz.base.AoCDay;
import com.dwelguisz.utilities.Coord2D;
import org.apache.commons.lang3.tuple.Pair;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class ChristmasTreeFarm extends AoCDay {
    List<Long> density;
    public void solve() {
        timeMarkers[0] = Instant.now().toEpochMilli();
        List<String> lines = readResoruceFile(2025, 12, false, 0);
        List<Pair<Coord2D, List<Integer>>> values = parseLines(lines);
        timeMarkers[1] = Instant.now().toEpochMilli();
        part1Answer = solutionPart1(values);
        timeMarkers[2] = Instant.now().toEpochMilli();
        part2Answer = solutionPart2();
        timeMarkers[3] = Instant.now().toEpochMilli();
        printExplanation = true;
        documentation();
    }

    public List<Pair<Coord2D, List<Integer>>> parseLines(List<String> lines) {
        List<Pair<Coord2D, List<Integer>>> areas = new ArrayList<>();
        List<String> splits = Arrays.stream(lines.stream()
                .collect(Collectors.joining(","))
                .split(",,"))
                .collect(Collectors.toList());
        density = splits.subList(0, splits.size() - 1).stream()
                .map(s -> Arrays.stream(s.split("")).filter(s1 -> s1.equals("#")).count())
                .collect(Collectors.toList());
        List<String> parse = Arrays.stream(splits.get(splits.size()-1).split(",")).toList();
        for(String s : parse) {
            String[] temp = s.split(": ");
            String[] lengths = temp[0].split("x");
            List<Integer> quantities = Arrays.stream(temp[1].split(" ")).map(Integer::parseInt).collect(Collectors.toList());
            areas.add(Pair.of(new Coord2D(Integer.parseInt(lengths[0]), Integer.parseInt(lengths[1])), quantities));
        }
        return areas;
    }

    public long solutionPart1(List<Pair<Coord2D, List<Integer>>> values) {
        long results = 0l;
        for (Pair<Coord2D, List<Integer>> pair : values) {
            int min_space = 0;
            for (int i = 0; i < pair.getRight().size(); i++) {
                min_space += pair.getRight().get(i) * density.get(i);
            }
            int total_area = pair.getLeft().x * pair.getLeft().y;
            if (min_space > total_area) {
                results += 0;
            } else {
                int most_presents = Math.floorDiv(pair.getLeft().x,  3) * Math.floorDiv(pair.getLeft().y, 3);
                int total_presents = pair.getRight().stream().reduce(0, Integer::sum);
                results += (total_presents <= most_presents) ? 1 : 0;
            }
        }
        return results;
    }
    public long solutionPart2() {
        return 0l;
    }

    void documentation() {
        puzzleName = "Christmas Tree Farm";
        difficultLevel = "3 out of 10";
        inputDescription = "shapes of the presents, and then regions with a size and how many of each present have to fit";
        skills = List.of("Area calculation", "Looking at the input");
        setup = """
## Parsing
The sections are separated by blank lines. For each shape, we only need the number of `#`. The last section has the regions, where
each line is `[WIDTH]x[LENGTH]: [QUANTITIES]`.
""";
        part1Solution = """
We need to count the regions that can fit all of their presents. In general, this is a hard packing problem, but two quick
checks are enough for my input:

1. If the presents have more `#` than the region has spaces, they can't fit.
2. Every present fits in a 3x3 square. If the region has enough 3x3 squares for all of the presents, they fit without any packing.

```java
                int most_presents = Math.floorDiv(pair.getLeft().x,  3) * Math.floorDiv(pair.getLeft().y, 3);
                int total_presents = pair.getRight().stream().reduce(0, Integer::sum);
                results += (total_presents <= most_presents) ? 1 : 0;
```

Every region in my input is decided by one of these checks. This won't work for every input. A region
that is between the two checks is counted as not fitting, but it might fit if the presents are packed together.
""";
        part2Solution = """
There is no puzzle to solve for part 2. It is the last day of the year, so the code just returns 0.
""";
    }
}
