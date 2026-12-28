package com.dwelguisz.year2026;

import com.dwelguisz.base.AoCDay;

import java.time.Instant;
import java.util.List;

public class WordPass extends AoCDay {
    String seed;
    Integer password_start;
    Integer password_length;


    public void solve() {
        timeMarkers[0] = Instant.now().toEpochMilli();
        List<String> lines = readResoruceFile(2026, 8, false, 0);
        List<String> values = parseLines(lines);
        timeMarkers[1] = Instant.now().toEpochMilli();
        part1Answer = solutionPart1(values);
        timeMarkers[2] = Instant.now().toEpochMilli();
        part2Answer = solutionPart2(values);
        timeMarkers[3] = Instant.now().toEpochMilli();
        printExplanation = true;
        documentation();
    }

    public List<String> parseLines(List<String> lines) {
        seed = lines.get(0).split(": ")[1];
        password_start = Integer.parseInt(lines.get(1).split(": ")[1]);
        password_length = Integer.parseInt(lines.get(2).split(": ")[1]);
        return lines;
    }

    public String solutionPart1(List<String> values) {
        int currentStep = 1;
        StringBuilder currentSeed = new StringBuilder(seed);
        int neededLength = password_length + password_start;
        while(currentSeed.length() < neededLength) {
            String tmp = new StringBuilder(currentSeed.substring(currentStep-1, currentStep*2-1)).reverse().toString();
            currentSeed.append(tmp);
            currentStep++;
        }
        return currentSeed.substring(password_start-1, neededLength-1);
    }

    public String solutionPart2(List<String> values) {
        Long upgradedStart = 100000000000000L + password_start;
        Long neededLength = upgradedStart + password_length;
        StringBuilder newPassword = new StringBuilder();
        for (long i = upgradedStart; i < neededLength; i++) {
            long value = i;
            while(value > seed.length()) {
                value = previousLocation(value, seed.length());
            }
            newPassword.append(seed.charAt((int) value-1));
        }
        return newPassword.toString();
    }

    public long triangleReverse(long location) {
        long sqrt = (long) Math.sqrt(location * 2);
        long first = (long) (Math.ceil(sqrt) + 1);
        while (first > 0) {
            long t1 = (long) ((Math.pow(first - 1,2) + (first-1))/2);
            long t2 = (long) ((Math.pow(first,2) + first)/2);
            if (t1 < location && location <= t2) {
                return first;
            }
            first--;
        }
        return -100000;
    }

    Long previousLocation(long target, long length) {
        long triangular_base = target - length;
        long covering_triangle = triangleReverse(triangular_base);
        long previous_triangle = (covering_triangle * (covering_triangle-1))/2;
        long reverse = covering_triangle - (triangular_base -  previous_triangle);
        return reverse + covering_triangle;

    }

    void documentation() {
        puzzleName = "Word Pass";
        difficultLevel = "4 out of 10";
        inputDescription = "a seed, the start of the password and the length of the password";
        skills = List.of("Strings", "Triangular numbers", "Working backwards");
        setup = """
## Parsing
There are three lines, and the value that we need is after the `: ` on each one.

## How the string grows
Start with the seed. On step 1, add 1 character to the end. On step 2, add 2 characters, and so on. The characters added on
step `n` are the `n` characters starting at position `n`, reversed.
""";
        part1Solution = """
For part 1, build the string until it is long enough and then take the password out of it.

```java
        while(currentSeed.length() < neededLength) {
            String tmp = new StringBuilder(currentSeed.substring(currentStep-1, currentStep*2-1)).reverse().toString();
            currentSeed.append(tmp);
            currentStep++;
        }
```
""";
        part2Solution = """
For part 2, the password starts 100,000,000,000,000 characters later, so the string cannot be built. Instead, work backwards. Every
character was copied from an earlier position. Keep going back until the position is inside of the seed.

After `n` steps, `1 + 2 + ... + n` characters have been added, which is a triangular number. To find the step that added a
character, find the first triangular number that covers its position. From there, we know how far into that step it is,
and undoing the reverse gives the position it was copied from.

```java
        long triangular_base = target - length;
        long covering_triangle = triangleReverse(triangular_base);
        long previous_triangle = (covering_triangle * (covering_triangle-1))/2;
        long reverse = covering_triangle - (triangular_base -  previous_triangle);
        return reverse + covering_triangle;
```

A nice thing about this puzzle is that part 1 can be used as a test case for part 2.
""";
    }
}
