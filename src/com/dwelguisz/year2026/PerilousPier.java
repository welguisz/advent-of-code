package com.dwelguisz.year2026;

import com.dwelguisz.base.AoCDay;
import com.dwelguisz.utilities.Coord2D;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class PerilousPier extends AoCDay {
    public void solve() {
        timeMarkers[0] = Instant.now().toEpochMilli();
        List<String> lines = readResoruceFile(2026, 4, true, 0);
        timeMarkers[1] = Instant.now().toEpochMilli();
        part1Answer = solutionPart1(lines);
        timeMarkers[2] = Instant.now().toEpochMilli();
        part2Answer = solutionPart2(lines);
        timeMarkers[3] = Instant.now().toEpochMilli();
        printExplanation = true;
    }

    Long solutionPart1(List<String> lines) {
        Long count = 0L;
        return lines.stream().map(this::howManyCharacters).reduce(0L, (a, b) -> a+ b);
    }

    Long solutionPart2(List<String> lines) {
        return 0L;
    }

    Long howManyCharacters(String s) {
        if (!s.contains("?")) {
            return 0L;
        } else if (s.chars().allMatch(c -> c == '?')) {
            return 1L;
        } else {
            return 0L;
        }
    }
}
