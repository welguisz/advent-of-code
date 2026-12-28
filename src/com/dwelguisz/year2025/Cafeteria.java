package com.dwelguisz.year2025;

import com.dwelguisz.base.AoCDay;
import org.apache.commons.lang3.tuple.Pair;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Stack;

public class Cafeteria extends AoCDay {
    List<Long> ingredients;

    public void solve() {
        timeMarkers[0] = Instant.now().toEpochMilli();
        List<String> lines = readResoruceFile(2025, 5, false, 0);
        List<Pair<Long,Long>> freshIngredients = parseLines(lines);
        timeMarkers[1] = Instant.now().toEpochMilli();
        part1Answer = solutionPart1(freshIngredients);
        timeMarkers[2] = Instant.now().toEpochMilli();
        part2Answer = solutionPart2(freshIngredients);
        timeMarkers[3] = Instant.now().toEpochMilli();
        printExplanation = true;
        documentation();
    }

    List<Pair<Long, Long>> parseLines(List<String> lines) {
        List<Pair<Long, Long>> res = new ArrayList<>();
        boolean firstPart = true;
        ingredients = new ArrayList<>();
        for (String line : lines) {
            if (line.isEmpty()) {
                firstPart = false;
                continue;
            }
            if (firstPart) {
                String[] splits = line.split("-");
                res.add(Pair.of(Long.parseLong(splits[0]), Long.parseLong(splits[1])));
            } else {
                ingredients.add(Long.parseLong(line));
            }
        }
        return res;
    }

    long solutionPart1(List<Pair<Long,Long>> freshIngredients) {
        return ingredients.stream().filter(i -> isFresh(freshIngredients, i)).count();
    }

    boolean isFresh(List<Pair<Long, Long>> freshIngredients, Long ingredient) {
        for(Pair<Long, Long> freshIngredient : freshIngredients) {
            if ((freshIngredient.getLeft() <= (ingredient)) && (ingredient <= freshIngredient.getRight())) {
                return true;
            }
        }
        return false;
    }
    long solutionPart2(List<Pair<Long,Long>> freshIngredients) {
        List<Pair<Long,Long>> ingredients = new ArrayList<>(freshIngredients);
        Collections.sort(ingredients, (a,b) -> a.getLeft() < b.getLeft() ? -1 : 1);
        Stack<Pair<Long,Long>> finalIngredients = new Stack<>();
        finalIngredients.push(ingredients.remove(0));
        while (!ingredients.isEmpty()) {
            Pair<Long,Long> pair = finalIngredients.pop();
            Long x = pair.getLeft();
            Long y = pair.getRight();
            Pair<Long,Long> next = ingredients.remove(0);
            Long a = next.getLeft();
            Long b = next.getRight();
            if (a <= y) {
                finalIngredients.push(Pair.of(x, Long.max(b, y)));
            } else {
                finalIngredients.push(pair);
                finalIngredients.push(next);
            }
        }
        return finalIngredients.stream().map(i -> (i.getRight() - i.getLeft()) + 1).reduce(0L, Long::sum);
    }

    void documentation() {
        puzzleName = "Cafeteria";
        difficultLevel = "2 out of 10";
        inputDescription = "ranges of fresh ingredient IDs, a blank line, and then a list of ingredient IDs";
        skills = List.of("Merging intervals", "Sorting", "Stack");
        setup = """
## Parsing
The lines before the blank line are ranges and become pairs of longs. The lines after it are the ingredient IDs.

## General approach to both parts
An ingredient is fresh if its ID is in at least one of the ranges. Both ends of a range are included and ranges can overlap.
""";
        part1Solution = """
For part 1, count the ingredients that are in at least one range. For each ingredient, go through the ranges and stop at the
first one that contains it.
""";
        part2Solution = """
For part 2, count all of the IDs that are fresh. The ranges are too large to list every ID and they overlap, so
the ranges need to be merged first.

1. Sort the ranges by where they start.
2. Compare the next range with the last merged range, which is on the top of the stack.
3. If the next range starts before the last one ends, combine them. If not, push it as a new range.

```java
            if (a <= y) {
                finalIngredients.push(Pair.of(x, Long.max(b, y)));
            } else {
                finalIngredients.push(pair);
                finalIngredients.push(next);
            }
```

The `Long.max` is needed because one range can be completely inside of another one. The answer is the sum of
`end - start + 1` for the merged ranges.
""";
    }
}
