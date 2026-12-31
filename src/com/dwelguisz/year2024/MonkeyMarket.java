package com.dwelguisz.year2024;

import com.dwelguisz.base.AoCDay;
import com.dwelguisz.utilities.Coord2D;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.stream.Collectors;

public class MonkeyMarket extends AoCDay {

    static final int PATTERNS = 19 * 19 * 19 * 19;

    public void solve() {
        timeMarkers[0] = Instant.now().toEpochMilli();
        List<String> lines = readResoruceFile(2024, 22, false, 0);
        List<Integer> startingSecrets = lines.stream().map(Integer::parseInt).toList();
        timeMarkers[1] = Instant.now().toEpochMilli();
        part1Answer = solutionPart1(startingSecrets);
        timeMarkers[2] = Instant.now().toEpochMilli();
        part2Answer = solutionPart2(startingSecrets);
        timeMarkers[3] = Instant.now().toEpochMilli();
        printExplanation = true;
        documentation();
    }

    int calculateOneSecret(int startingSecret) {
        int x = startingSecret;
        for (int i = 0; i < 2000; i++) {
            x = oneEvolution(x);
        }
        return x;
    }

    long solutionPart1(List<Integer> startingSecrets) {
        return startingSecrets.stream().mapToLong(this::calculateOneSecret).reduce(0L, Long::sum);
    }

    int oneEvolution(int secret) {
        int x = secret;
        x = ((x << 6) ^ x) & 0xFFFFFF;
        x = ((x >> 5) ^ x) & 0xFFFFFF;
        return ((x << 11) ^ x) & 0xFFFFFF;
    }

    long solutionPart2(List<Integer> startingSecrets) {
        int[] total = new int[PATTERNS];
        int[] lastBuyer = new int[PATTERNS];
        int buyer = 0;
        int best = 0;
        for (int secret: startingSecrets) {
            buyer++;
            int x = secret;
            int last = x % 10;
            int pattern = 0;
            for (int i = 0; i < 2000; i++) {
                x = oneEvolution(x);
                int price = x % 10;
                pattern = (pattern * 19 + price - last + 9) % PATTERNS;
                last = price;
                if (i >= 3 && lastBuyer[pattern] != buyer) {
                    lastBuyer[pattern] = buyer;
                    total[pattern] += price;
                    best = Math.max(best, total[pattern]);
                }
            }
        }
        return best;
    }

    void documentation() {
        puzzleName = "Monkey Market";
        difficultLevel = "5 out of 10";
        inputDescription = "lines with the starting secret number for each buyer";
        skills = List.of("Bit manipulation", "Base 19 numbers", "Arrays");
        setup = """
## Parsing
Each line is an integer.

## General approach to both parts
Multiplying by 64, dividing by 32 and multiplying by 2048 are all shifts. The modulo is a power of 2, so it can be done with an `&`.

```java
        x = ((x << 6) ^ x) & 0xFFFFFF;
        x = ((x >> 5) ^ x) & 0xFFFFFF;
        return ((x << 11) ^ x) & 0xFFFFFF;
```
""";
        part1Solution = """
For part 1, calculate the 2000th secret number for each buyer and add them up.
""";
        part2Solution = """
For part 2, find the four price changes that get the most bananas. The monkey sells the first time that it sees the four changes for each buyer.

### My original solution
Keep the last four changes in a queue and turn them into a list. The list was the key for a map with the total and for a set with
the lists that this buyer already had. This made a new list for each of the 4 million prices and took 1252 ms.

### What Claude helped with
Each change is from -9 to 9, which is 19 values. Claude suggested adding 9 to each one and using the four changes as a 4 digit number in base 19.
There are only 130,321 of these, so arrays can be used instead of the map and the set.

```java
                pattern = (pattern * 19 + price - last + 9) % PATTERNS;
```

The modulo removes the oldest change. To know if a buyer already had a pattern, `lastBuyer` stores the last buyer that had it, so nothing has to be
cleared for the next buyer.

It now runs in about 35 ms.
""";
    }
}
