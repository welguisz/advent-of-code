package com.dwelguisz.year2026;

import com.dwelguisz.base.AoCDay;
import com.google.common.collect.ImmutableList;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class PerilousPier extends AoCDay {
    private static ImmutableList<Character> ALLOWED_CHARS = ImmutableList.of('r','o','y','g','b','v');
    private static final Pattern REPEATED_CHARACTERS = Pattern.compile("(.+)\\1*");

    public void solve() {
        timeMarkers[0] = Instant.now().toEpochMilli();
        List<String> lines = readResoruceFile(2026, 4, false, 0);
        timeMarkers[1] = Instant.now().toEpochMilli();
        part1Answer = solutionPart1(lines);
        timeMarkers[2] = Instant.now().toEpochMilli();
        part2Answer = solutionPart2(lines);
        timeMarkers[3] = Instant.now().toEpochMilli();
        printExplanation = true;
        documentation();
    }

    Long solutionPart1(List<String> lines) {
        Long count = 0L;
        return lines.stream().map(this::findRepeatingString).reduce(0L, (a, b) -> a+ b);
    }

    Long solutionPart2(List<String> lines) {
        return findRepeatingString(lines.stream().collect(Collectors.joining()));
    }

    Long findRepeatingString(String s) {
        for (int i = 0; i < s.length(); i++) {
            String prefix = s.substring(0, i+1);
            String suffix = s.substring(i+1);
            boolean possible = true;
            for (int j = 0; j < suffix.length(); j++) {
                Integer prefix_index = j % prefix.length();
                String prefix_code = prefix.substring(prefix_index, prefix_index + 1);
                String suffix_code = suffix.substring(j, j+1);
                if (suffix_code.equals("?")) {
                    continue;
                }
                if (prefix_code.equals("?")) {
                    StringBuilder newPrefix = new StringBuilder(prefix);
                    newPrefix.setCharAt(prefix_index, suffix_code.charAt(0));
                    prefix = newPrefix.toString();
                    continue;
                }
                if (prefix_code.equals(suffix_code)) {
                    continue;
                }
                possible = false;
                break;
            }
            if (possible) {
                return (long) prefix.length();
            }
        }
        return (long) s.length();
    }

    void documentation() {
        puzzleName = "Perilous Pier";
        difficultLevel = "2 out of 10";
        inputDescription = "lines of color letters where some are unknown (`?`)";
        skills = List.of("Strings", "Pattern matching", "Wildcards");
        setup = """
## General approach to both parts
Find the length of the shortest pattern that can be repeated to make the string. A `?` can be any letter.

Try each prefix, starting with a length of 1, and compare it against the rest of the string:

* If the letter in the string is `?`, it matches anything.
* If the letter in the prefix is `?`, we now know what it has to be, so fill it in.
* If the letters are different, this prefix does not work. Try the next length.

```java
                if (suffix_code.equals("?")) {
                    continue;
                }
                if (prefix_code.equals("?")) {
                    StringBuilder newPrefix = new StringBuilder(prefix);
                    newPrefix.setCharAt(prefix_index, suffix_code.charAt(0));
                    prefix = newPrefix.toString();
                    continue;
                }
```

Filling in the `?` is the important step. Without it, the same `?` could match two different letters.
""";
        part1Solution = """
For part 1, find the shortest pattern for each line and add up the lengths.

```java
        return lines.stream().map(this::findRepeatingString).reduce(0L, (a, b) -> a+ b);
```
""";
        part2Solution = """
For part 2, join all of the lines into one string and find the shortest pattern for that.

```java
        return findRepeatingString(lines.stream().collect(Collectors.joining()));
```
""";
    }
}
