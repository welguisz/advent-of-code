package com.dwelguisz.year2026;

import com.dwelguisz.base.AoCDay;
import com.google.common.collect.ImmutableList;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class FulminatingFarmland extends AoCDay {
    public void solve() {
        timeMarkers[0] = Instant.now().toEpochMilli();
        List<String> lines = readResoruceFile(2026, 2, false, 0);
        List<Character> values = parseLines(lines);
        timeMarkers[1] = Instant.now().toEpochMilli();
        part1Answer = solutionPart1(values);
        timeMarkers[2] = Instant.now().toEpochMilli();
        part2Answer = solutionPart2(values);
        timeMarkers[3] = Instant.now().toEpochMilli();
        printExplanation = true;
        documentation();
    }

    List<Character> parseLines(List<String> lines) {
        return lines.get(0).chars().mapToObj(c -> (char) c).toList();
    }

    Long solutionPart1(List<Character> values) {
        Long distance = 0L;
        Character currentChar = 'r';
        for (Character c : values) {
            Integer step = distanceToNextCharacter(currentChar, c);
            distance += step;
            currentChar = c;
        }
        return distance;
    }

    Integer distanceToNextCharacter(Character currentChar, Character nextChar) {
        ImmutableList<Character> pattern = ImmutableList.of('r','o','y','g','b','v');
        Integer currentPos = pattern.indexOf(currentChar);
        Integer nextPos = pattern.indexOf(nextChar);
        Integer diff = nextPos - currentPos;
        diff = (diff < 1) ? diff + pattern.size() : diff;
        return diff;
    }

    Long solutionPart2(List<Character> values) {
        ImmutableList<Character> pattern = ImmutableList.of('r','o','y','g','b','v');
        ImmutableList<Character> order = ImmutableList.of('r','v','b','g','y','o');

        Map<Character, Long> valueMap = values.stream()
                .collect(Collectors.groupingBy(Character::valueOf, Collectors.counting()));
        Long distance = 0L;
        Integer pos = 0;
        Integer nextStep = 5;
        for (Character c : order) {
            Long value = valueMap.getOrDefault(c, 0L);
            Long trueValue = (pos == 0) ? value : value - 1;
            distance += (value != 0) ? trueValue * 6 : 0;
            int nextPos = pos + 1;
            if (nextPos == order.size()) {
                return distance;
            }
            if (valueMap.getOrDefault(order.get(nextPos), 0L) == 0L) {
                nextStep--;
            } else {
                distance += nextStep;
                nextStep = 5;
            }
            pos = nextPos;
        }
        return distance;
    }

    void documentation() {
        puzzleName = "Fulminating Farmland";
        difficultLevel = "2 out of 10";
        inputDescription = "one long string made of the letters `r`, `o`, `y`, `g`, `b`, `v`";
        skills = List.of("Modular arithmetic", "Counting", "Greedy");
        setup = """
## Parsing
The input is a single line, so it is turned into a list of characters.

## General approach to both parts
Think of the six colors as a wheel in the order `r, o, y, g, b, v`. We start at `r` and only move forward.
Going from one color to the next costs the number of steps around the wheel, and asking for the color
that we are already on costs a full turn of 6.
""";
        part1Solution = """
For part 1, follow the colors in the order given and add up the steps.

```java
        Integer diff = nextPos - currentPos;
        diff = (diff < 1) ? diff + pattern.size() : diff;
        return diff;
```
""";
        part2Solution = """
For part 2, the colors can be in any order and we want the longest distance. The most expensive move is
staying on the same color (6 steps), and the next most expensive is going to the color just behind us (5 steps).

So there is no need to try different orders. Count each color, use up all of one color, and then step
backwards around the wheel: `r, v, b, g, y, o`. Every repeat costs 6 and every change of color costs 5.
If a color is missing from the input, then the step to the following color gets 1 shorter.

```java
            Long trueValue = (pos == 0) ? value : value - 1;
            distance += (value != 0) ? trueValue * 6 : 0;
```
""";
    }
}
