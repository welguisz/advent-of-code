package com.dwelguisz.year2024;

import com.dwelguisz.base.AoCDay;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class ChronospatialComputer extends AoCDay {

    Long registerA;
    Long registerB;
    Long registerC;
    List<Integer> instructions = new ArrayList<>();
    int instructionPointer = 0;

    public void solve() {
        timeMarkers[0] = Instant.now().toEpochMilli();
        List<String> lines = readResoruceFile(2024, 17, false, 0);
        parseLines(lines);
        timeMarkers[1] = Instant.now().toEpochMilli();
        part1Answer = solutionPart1();
        timeMarkers[2] = Instant.now().toEpochMilli();
        part2Answer = solutionPart2(lines.get(4).split(":\\s+")[1]);
        timeMarkers[3] = Instant.now().toEpochMilli();
        printExplanation = true;
        documentation();
    }

    void parseLines(List<String> lines) {
        registerA = Long.parseLong(lines.get(0).split(":\\s+")[1]);
        registerB = Long.parseLong(lines.get(1).split(":\\s+")[1]);
        registerC = Long.parseLong(lines.get(2).split(":\\s+")[1]);
        instructions = Arrays.stream(lines.get(4).split(":\\s+")[1].split(",")).map(Integer::parseInt).collect(Collectors.toList());
    }

    long getOperand(int operand) {
        if (operand <= 3) {
            return operand;
        } else if (operand == 4) {
            return registerA;
        } else if (operand == 5) {
            return registerB;
        } else if (operand == 6) {
            return registerC;
        } else if (operand == 7) {
            throw new RuntimeException("Not allowed");
        }
        return -1;
    }

    List<Long> runProgram() {
        boolean run = true;
        List<Long> values = new ArrayList<>();
        while (instructionPointer < instructions.size()) {
            int opcode = instructions.get(instructionPointer);
            if (opcode == 0) {
                registerA >>= getOperand(instructions.get(instructionPointer+1));
            } else if (opcode == 1) {
                registerB ^= instructions.get(instructionPointer+1);
            } else if (opcode == 2) {
                registerB = (long) getOperand(instructions.get(instructionPointer+1)) & 0x7;
            } else if (opcode == 3) {
                if (registerA != 0) {
                    instructionPointer = instructions.get(instructionPointer+1)-2;
                }
            } else if (opcode == 4) {
                registerB ^= registerC;
            } else if (opcode == 5) {
                values.add(getOperand(instructions.get(instructionPointer+1)) & 0x7);
            } else if (opcode == 6) {
                registerB = registerA >> getOperand(instructions.get(instructionPointer+1));
            } else if (opcode == 7) {
                registerC = registerA >> getOperand(instructions.get(instructionPointer+1));
            }
            instructionPointer+=2;
        }
        return values;
    }

    String solutionPart1() {
        List<Long> values = runProgram();
        return values.stream().map(v -> ""+v).collect(Collectors.joining(","));
    }

    List<Long> findPossibleNumbers(List<Long> possibleValues, int shiftAmount, String expected, int substringStart) {
        List<Long> nextValues = new ArrayList<>();
        for (Long possibleValue : possibleValues) {
            for (long k = 0; k < 8; k++) {
                registerA = possibleValue;
                registerA += k << shiftAmount;
                long temp = registerA;
                registerB = 0L;
                registerC = 0L;
                instructionPointer = 0;
                List<Long> values = runProgram();
                String t = values.stream().map(s -> "" + s).collect(Collectors.joining(","));
                if (t.length() > 27 && expected.substring(substringStart).equals(t.substring(substringStart))) {
                    nextValues.add(temp);
                }
            }
        }
        return nextValues;
    }

    long solutionPart2(String expected) {
        List<Long> possible_values = new ArrayList<>();
        possible_values.add(0L);
        for (int i = 0; i < 16; i++) {
            possible_values = findPossibleNumbers(possible_values, (15-i)*3, expected, 32-(2*(i+1)));
            //System.out.println("After iteration " + (i+1)+ ", possible_values contains " + possible_values);
        }
        return possible_values.stream().mapToLong(l -> l).min().getAsLong();
    }

    void documentation() {
        puzzleName = "Chronospatial Computer";
        difficultLevel = "7 out of 10";
        inputDescription = "the values of three registers and a program, which is a list of numbers from 0 to 7";
        skills = List.of("Simulation", "Bit manipulation", "Working backward");
        setup = """
## Parsing
Read the three registers and the list of instructions.

## General approach to both parts
Run the program. Each instruction is an opcode and an operand. Dividing by a power of 2 is the same as shifting to the right.
""";
        part1Solution = """
For part 1, run the program and join the output with commas.
""";
        part2Solution = """
For part 2, find the smallest value for register A that makes the program print a copy of itself. The answer has 14 digits,
so trying every value would take too long.

In my program, A is shifted by 3 bits each time through the loop and one number is printed. So the output has one number for every 3 bits of A,
and the last number depends only on the highest 3 bits.

1. Start with the highest 3 bits and try the values from 0 to 7.
2. Keep the ones where the end of the output matches the end of the program.
3. For each of these, try the next 3 bits, and match one more number.

After 16 rounds, the answer is the smallest value that is left.
""";
    }
}
