package com.dwelguisz.year2025;

import com.dwelguisz.base.AoCDay;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class Factory extends AoCDay {
    public class FactoryMachines {
        String finalState;
        List<List<Integer>> buttons;
        List<Integer> joltageRequirements;
        int[] buttonXORs;
        int finalBitMask;

        public FactoryMachines(
                String finalState,
               List<List<Integer>> buttons,
               List<Integer> joltageRequirements) {
            this.finalState = finalState;
            this.buttons = buttons;
            this.joltageRequirements = joltageRequirements;
            createButtonXORs();
            createFinalBitMask();
        }

        void createButtonXORs() {
            buttonXORs = new int[buttons.size()];
            Arrays.fill(buttonXORs, 0);
            int i = 0;
            for(List<Integer> button : buttons) {
                buttonXORs[i] = 0;
                for (Integer b : button) {
                    buttonXORs[i] |= 1 << b;
                }
                i++;
            }
        }

        void createFinalBitMask() {
            finalBitMask = 0;
            for (int i = 0; i < finalState.length(); i++) {
                if (finalState.charAt(i) == '#') finalBitMask |= 1 << i;
            }
        }

        public int solve() {
            int best = Integer.MAX_VALUE;
            for (int combo = 0; combo < (1 << buttonXORs.length); combo++) {
                int lights = 0;
                for (int b = 0; b < buttonXORs.length; b++) {
                    if ((combo & (1 << b)) != 0) lights ^= buttonXORs[b];
                }
                if (lights == finalBitMask) best = Math.min(best, Integer.bitCount(combo));
            }
            if (best == Integer.MAX_VALUE) throw new IllegalStateException("No combinations works for " + finalState);
            return best;
        }

        static final int IMPOSSIBLE = 1_000_000;
        List<List<Integer>> combosByPattern;
        int[][] added;

        public int solvePart2() {
            int counters = joltageRequirements.size();
            combosByPattern = new ArrayList<>();
            for (int i = 0; i < (1 << counters); i++) {
                combosByPattern.add(new ArrayList<>());
            }
            added = new int[1 << buttonXORs.length][counters];
            for (int combo = 0; combo < added.length; combo++) {
                int pattern = 0;
                for (int b = 0; b < buttonXORs.length; b++) {
                    if ((combo & (1 << b)) == 0) continue;
                    pattern ^= buttonXORs[b];
                    for (int c: buttons.get(b)) added[combo][c]++;
                }
                combosByPattern.get(pattern).add(combo);
            }
            return fewestPresses(joltageRequirements.stream().mapToInt(Integer::intValue).toArray());
        }

        int fewestPresses(int[] need) {
            int odd = 0;
            boolean done = true;
            for (int c = 0; c < need.length; c++) {
                if (need[c] % 2 == 1) odd |= 1 << c;
                if (need[c] != 0) done = false;
            }
            if (done) return 0;

            int best = IMPOSSIBLE;
            for(int combo : combosByPattern.get(odd)) {
                int[] half = new int[need.length];
                boolean fits = true;
                for (int c = 0; c < need.length && fits; c++) {
                    int left = need[c] - added[combo][c];
                    fits = left >= 0;
                    half[c] = left/2;
                }
                if (fits) {
                    best = Math.min(best, Integer.bitCount(combo) + 2 * fewestPresses(half));
                }
            }
            return best;
        }
    }

    public void solve() {
        timeMarkers[0] = Instant.now().toEpochMilli();
        List<String> lines = readResoruceFile(2025, 10, false, 0);
        List<FactoryMachines> factories = parseLines(lines);
        timeMarkers[1] = Instant.now().toEpochMilli();
        part1Answer = solutionPart1(factories);
        timeMarkers[2] = Instant.now().toEpochMilli();
        part2Answer = solutionPart2(factories);
        timeMarkers[3] = Instant.now().toEpochMilli();
        printExplanation = true;
        documentation();
    }

    public List<FactoryMachines> parseLines(List<String> lines) {
        List<FactoryMachines> factories = new ArrayList<>();
        for (String line : lines) {
            int closeBracketLoc = line.indexOf(']');
            int openCurlyLoc = line.indexOf('{');
            String finalState = line.substring(1, closeBracketLoc).trim();
            String joltageLevel = line.substring(openCurlyLoc+1,line.length()-1).trim();
            String button = line.substring(closeBracketLoc + 3, openCurlyLoc-2).trim();
            List<Integer> finalLevel = Arrays.stream(joltageLevel.split(",")).map(Integer::parseInt).collect(Collectors.toList());
            List<String> buttonList = Arrays.stream(button.split("\\) \\(")).toList();
            List<List<Integer>> buttons = new ArrayList<>();
            for (String buttonLine : buttonList) {
                List <Integer> buttonInts = Arrays.stream(buttonLine.split(",")).map(Integer::parseInt).collect(Collectors.toList());
                buttons.add(buttonInts);
            }
            factories.add(new FactoryMachines(finalState, buttons, finalLevel));
        }
        return factories;
    }

    public int solutionPart1(List<FactoryMachines> factories) {
        return factories.stream().map(FactoryMachines::solve).reduce(0, Integer::sum);
    }

    public long solutionPart2(List<FactoryMachines> factories) {
        return factories.stream().map(FactoryMachines::solvePart2).reduce(0, Integer::sum);
    }

    void documentation() {
        puzzleName = "Factory";
        difficultLevel = "8 out of 10";
        inputDescription = "lines with the lights `[.##.]`, the buttons `(1,3)` and the joltage requirements `{3,5,4,7}` for each machine";
        skills = List.of("Bitmasks", "XOR", "Recursion");
        setup = """
## Parsing
Each line is one machine. The lights are between `[` and `]`, each button is in `(` and `)`, and the joltage requirements are between `{` and `}`.

## General approach to both parts
Find the fewest button presses for each machine and add them up. The lights and the buttons are turned into bitmasks,
where each bit is a light. Pressing a button is an XOR.
""";
        part1Solution = """
For part 1, the buttons turn lights on and off, and we need to match the picture of the lights.

### My original solution
Search from all of the lights off, using a priority queue ordered by the number of presses. The lights were kept as a string.
This took 1621 ms.

### What Claude helped with
Pressing a button twice does nothing, so each button is pressed 0 or 1 times. Claude suggested trying every combination
of buttons, where each combination is a number and each bit is a button.

```java
                if (lights == finalBitMask) best = Math.min(best, Integer.bitCount(combo));
```

It now runs in about 8 ms.
""";
        part2Solution = """
For part 2, each press adds 1 to the counters for that button, and the counters have to match the joltage requirements.

### My original solution
Each counter is an equation, so I used Z3 to find the smallest number of presses. This took 1618 ms.

### What Claude helped with
Claude suggested using part 1 again. Look at which counters need an odd number:

1. The buttons that are pressed an odd number of times have to match the odd counters. This is the same as matching the lights in part 1.
2. Try each combination that matches. Press each of those buttons once and subtract it from the counters.
3. All of the counters are now even, and every button has an even number of presses left. Cut everything in half and solve the smaller problem.

```java
                    best = Math.min(best, Integer.bitCount(combo) + 2 * fewestPresses(half));
```

The numbers are cut in half each time, so it doesn't take many steps to get to 0. The combinations are grouped by
the lights that they match, so they are only calculated once for each machine.

It now runs in about 57 ms and doesn't need Z3.
""";
    }
}
