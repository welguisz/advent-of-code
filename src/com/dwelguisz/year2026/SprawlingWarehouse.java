package com.dwelguisz.year2026;

import com.dwelguisz.base.AoCDay;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SprawlingWarehouse extends AoCDay {
    public void solve() {
        timeMarkers[0] = Instant.now().toEpochMilli();
        List<String> lines = readResoruceFile(2026, 11, false, 0);
        List<String> regions = parseLines(lines);
        timeMarkers[1] = Instant.now().toEpochMilli();
        part1Answer = solutionPart1(regions);
        timeMarkers[2] = Instant.now().toEpochMilli();
        part2Answer = solutionPart2(regions);
        timeMarkers[3] = Instant.now().toEpochMilli();
        printExplanation = true;
    }

    List<String> parseLines(List<String> lines) {
        return new ArrayList<>(lines);
    }

    Long solutionPart1(List<String> lines) {
        Long acc = 2026L;
        for (String line : lines) {
            if(runInstruction(acc, line)) {
                Pattern addPattern = Pattern.compile("acc\\s*\\+\\s*(-?\\d+)");
                Pattern subPattern = Pattern.compile("(-?\\d+)\\s*-\\s*acc");
                Matcher addMatcher = addPattern.matcher(line);
                Matcher subMatcher = subPattern.matcher(line);
                if (addMatcher.find()) {
                    acc += Long.parseLong(addMatcher.group(1));
                }
                if (subMatcher.find()) {
                    acc = Long.parseLong(subMatcher.group(1)) - acc;
                }
            }
        }
        return acc;
    }

    boolean runInstruction(Long acc, String line) {
        if (!line.contains("if")) {
            return true;
        }
        Pattern ifPattern = Pattern.compile("acc ([><])\\s*(-?\\d+)");
        Matcher ifMatcher = ifPattern.matcher(line);
        if (ifMatcher.find()) {
            String ltOrgt = ifMatcher.group(1).trim();
            String number = ifMatcher.group(2).trim();
            boolean lessthan = ltOrgt.equals("<");
            Long num = Long.parseLong(number);
            return lessthan ? acc < num : acc > num;
        }
        return true;
    }

    Long solutionPart2(List<String> actions) {
        List<String> reverseActions = new ArrayList<>(actions);
        Collections.reverse(reverseActions);
        Long[] values = new Long[] {2026L, 2027L};
        for (String action : reverseActions) {
            String[] words = action.split("\\s+");
            Long[] reverseValues = new Long[]{};
            if (words[3].equals("+")) {
                reverseValues = new Long[values.length];{};
                for (int i = 0; i < values.length; i++) {
                    reverseValues[i] = values[i] - Long.parseLong(words[4]);
                }
            }
            if (words[3].equals("-")) {
                reverseValues = new Long[values.length];{};
                for (int i = 0; i < values.length; i++) {
                    reverseValues[(values.length-1)-i] = Long.parseLong(words[2])-values[i]+1;
                }
            }
            if (words.length == 5) {
                values = reverseValues;
                continue;
            }
            Long[] left = (words[7].equals(">")) ? values : reverseValues;
            Long[] right = (words[7].equals("<")) ? values : reverseValues;
            Long cut = (words[7].equals(">")) ? Long.parseLong(words[8]) + 1 : Long.parseLong(words[8]);
            List<Long> leftList = new ArrayList<>();
            for (Long value : left) {
                if (value < cut) {
                    leftList.add(value);
                }
            }
            List<Long> rightList = new ArrayList<>();
            for (Long value : right) {
                if (value > cut) {
                    rightList.add(value);
                }
            }
            List<Long> finalList = new ArrayList<>();
            finalList.addAll(leftList);
            if ((leftList.size() + rightList.size()) % 2 == 1) {
                finalList.add(cut);
            }
            finalList.addAll(rightList);
            values = finalList.toArray(new Long[0]);
        }
        Long acc = 0L;
        for (int i = 1; i < values.length; i+=2) {
            acc += values[i];
        }
        for (int i = 0; i < values.length; i+=2) {
            acc -= values[i];
        }
        return acc;
    }

}
