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

}
