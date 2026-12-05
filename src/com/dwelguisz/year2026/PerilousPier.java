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
}
