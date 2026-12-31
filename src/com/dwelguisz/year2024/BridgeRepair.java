package com.dwelguisz.year2024;

import com.dwelguisz.base.AoCDay;
import org.apache.commons.lang3.tuple.Pair;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

public class BridgeRepair extends AoCDay {
    public void solve() {
        timeMarkers[0] = Instant.now().toEpochMilli();
        List<String> lines = readResoruceFile(2024, 7, false, 0);
        List<Pair<Long, List<Long>>> equations = parseLines(lines);
        timeMarkers[1] = Instant.now().toEpochMilli();
        part1Answer = solutionPart1(equations);
        timeMarkers[2] = Instant.now().toEpochMilli();
        part2Answer = solutionPart2(equations) + (Long) part1Answer;
        timeMarkers[3] = Instant.now().toEpochMilli();
        printExplanation = true;
        documentation();
    }

    List<Pair<Long, List<Long>>> parseLines(List<String> lines) {
        List<Pair<Long, List<Long>>> equations = new ArrayList<>();
        for (String line : lines) {
            String[] parts = line.split(":\\s+");
            Long total = Long.parseLong(parts[0]);
            List<Long> operands = Arrays.stream(parts[1].split("\\s+")).map(Long::parseLong).collect(Collectors.toList());
            equations.add(Pair.of(total, operands));
        }
        return equations;
    }

    long solutionPart1(List<Pair<Long, List<Long>>> equations) {
        return equations.stream()
                .filter(e -> validEquationPart1_R2l(e.getLeft(), e.getRight(), false))
                .map(Pair::getLeft)
                .mapToLong(l -> l).sum();
    }

    boolean validEquationPart1_l2R(Long total, List<Long> operands, boolean part2) {
        Queue<Long> possibleAnswers = new LinkedList<>();
        possibleAnswers.add(operands.get(0));
        for (int i = 1; i < operands.size(); i++) {
            Queue<Long> nextAnswers = new LinkedList<>();
            while (!possibleAnswers.isEmpty()) {
                long temp = possibleAnswers.poll();
                long mulTotal = temp * operands.get(i);
                long addTotal = temp + operands.get(i);
                if (mulTotal <= total) {
                    nextAnswers.add(mulTotal);
                }
                if (addTotal <= total) {
                    nextAnswers.add(addTotal);
                }
                if (part2) {
                    Long concatTotal = Long.parseLong(temp + operands.get(i).toString());;
                    if (concatTotal <= total) {
                        nextAnswers.add(concatTotal);
                    }
                }
            }
            possibleAnswers = nextAnswers;
        }
        return possibleAnswers.contains(total);
    }

    boolean validEquationPart1_R2l(Long total, List<Long> operands, boolean part2) {
        Queue<Long> possibleAnswers = new LinkedList<>();
        Stack<Long> stackOperands = new Stack<>();
        operands.forEach(operand -> stackOperands.push(operand));
        possibleAnswers.add(total);
        while (stackOperands.size() > 1 && !possibleAnswers.isEmpty()) {
            long operand = stackOperands.pop();
            Queue<Long> nextAnswers = new LinkedList<>();
            while (!possibleAnswers.isEmpty()) {
                long temp = possibleAnswers.poll();
                if (temp - operand >= 0) {
                    nextAnswers.add(temp - operand);
                }
                if (temp % operand == 0) {
                    nextAnswers.add(temp / operand);
                }
                if (part2) {
                    int operandLength = String.valueOf(operand).length();
                    String tempStr = String.valueOf(temp);
                    if (tempStr.length() >= operandLength) {
                        String firstPart = tempStr.substring(0, tempStr.length() - operandLength);
                        String secondPart = tempStr.substring(tempStr.length() - operandLength);
                        if (secondPart.equals(String.valueOf(operand)) && !firstPart.isEmpty()) {
                            nextAnswers.add(Long.parseLong(firstPart));
                        }
                    }
                }
            }
            possibleAnswers = nextAnswers;
        }
        return possibleAnswers.contains(stackOperands.pop());
    }


    long solutionPart2(List<Pair<Long, List<Long>>> equations) {
        return equations.stream()
                .filter(e -> !validEquationPart1_R2l(e.getLeft(), e.getRight(), false))
                .filter(e -> validEquationPart1_R2l(e.getLeft(), e.getRight(), true))
                .map(Pair::getLeft)
                .mapToLong(l -> l).sum();
    }

    void documentation() {
        puzzleName = "Bridge Repair";
        difficultLevel = "4 out of 10";
        inputDescription = "lines with a total and then a list of numbers, like `190: 10 19`";
        skills = List.of("Working backward", "Breadth first search");
        setup = """
## Parsing
Split each line on the `:`. The left side is the total and the right side is a list of numbers.

## General approach to both parts
Find out if the total can be made by putting operators between the numbers. Instead of starting from the first number,
start with the total and work backward from the last number:

* **Add:** subtract the number, if the result is not negative.
* **Multiply:** divide by the number, but only if it divides evenly.

Going backward removes most of the choices early, since many totals don't divide evenly. The forward version is
still in the code as `validEquationPart1_l2R`.
""";
        part1Solution = """
For part 1, use add and multiply. The equation is valid if one of the values that is left is the first number.
""";
        part2Solution = """
For part 2, there is a third operator that joins two numbers together. Going backward, the total has to end with the digits of
the number, and those digits are removed.

Equations that were valid in part 1 are still valid, so only the other ones are checked. Then the answer from part 1 is added.
""";
    }
}
