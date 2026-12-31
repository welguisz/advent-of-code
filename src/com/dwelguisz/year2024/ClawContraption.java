package com.dwelguisz.year2024;

import com.dwelguisz.base.AoCDay;
import com.dwelguisz.utilities.Coord2D;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class ClawContraption extends AoCDay {

   public static class ClawWork {
        public Coord2D buttonA;
        public Coord2D buttonB;
        public Coord2D prize;

        public ClawWork(Coord2D buttonA, Coord2D buttonB, Coord2D prize) {
            this.buttonA = buttonA;
            this.buttonB = buttonB;
            this.prize = prize;
        }

        public long cost(long offset) {
            long denominator = buttonA.determinant(buttonB, 0, 0);
            if (denominator == 0L) {
                return 0L;
            }
            long determinantB = prize.determinant(offset, offset, buttonB);
            if ((determinantB % denominator) != 0) {
                return 0L;
            }
            long buttonAPresses = determinantB / denominator;
            if ((((prize.y+offset) - buttonA.y * buttonAPresses) % buttonB.y) != 0) {
                return 0L;
            }
            long buttonBPresses = ((prize.y+offset) - buttonA.y * buttonAPresses) / buttonB.y;
            return buttonAPresses * 3 + buttonBPresses;
        }
    }

    public void solve() {
        timeMarkers[0] = Instant.now().toEpochMilli();
        List<String> lines = readResoruceFile(2024, 13, false, 0);
        List<ClawWork> clawWorks = parseLines(lines);
        timeMarkers[1] = Instant.now().toEpochMilli();
        part1Answer = solve(clawWorks, 0l);
        timeMarkers[2] = Instant.now().toEpochMilli();
        part2Answer = solve(clawWorks, 10000000000000L);
        timeMarkers[3] = Instant.now().toEpochMilli();
        printExplanation = true;
        documentation();
    }

    List<ClawWork> parseLines(List<String> lines) {
        Coord2D buttonA = new Coord2D(0, 0);
        Coord2D buttonB = new Coord2D(0, 0);
        Coord2D prize = new Coord2D(0, 0);
        List<ClawWork> clawWorks = new ArrayList<>();
        int lineNumber = 0;
        for(String line : lines) {
            if (line.isEmpty()) {
                clawWorks.add(new ClawWork(buttonA, buttonB, prize));
                lineNumber = 0;
            } else {
                if (lineNumber == 0) {
                    String[] s1 = line.split(", ");
                    int x = Integer.parseInt(s1[0].split("\\+")[1]);
                    int y = Integer.parseInt(s1[1].split("\\+")[1]);
                    buttonA = new Coord2D(x,y);
                } else if (lineNumber == 1) {
                    String[] s1 = line.split(", ");
                    int x = Integer.parseInt(s1[0].split("\\+")[1]);
                    int y = Integer.parseInt(s1[1].split("\\+")[1]);
                    buttonB = new Coord2D(x,y);
                } else if (lineNumber == 2) {
                    String[] s1 = line.split(", ");
                    int x = Integer.parseInt(s1[0].split("=")[1]);
                    int y = Integer.parseInt(s1[1].split("=")[1]);
                    prize = new Coord2D(x,y);
                }
                lineNumber++;
            }
        }
        clawWorks.add(new ClawWork(buttonA, buttonB, prize));
        return clawWorks;
    }

    long solve(List<ClawWork> clawWorks, Long offset) {
        return clawWorks.stream().mapToLong(c -> c.cost(offset)).sum();
    }

    void documentation() {
        puzzleName = "Claw Contraption";
        difficultLevel = "4 out of 10";
        inputDescription = "groups of three lines with the moves for button A, the moves for button B and the location of the prize";
        skills = List.of("Linear equations", "Cramer's rule");
        setup = """
## Parsing
Each group of three lines is one machine. Get the X and Y values from each line.

## General approach to both parts
Each machine is two equations with two unknowns, the number of times to press each button:

* `A.x * a + B.x * b = prize.x`
* `A.y * a + B.y * b = prize.y`

Use determinants to solve for `a`, and then use `a` to find `b`. If either one doesn't divide evenly, the prize can't be won and
the cost is 0. Otherwise, the cost is `3 * a + b`.
""";
        part1Solution = """
For part 1, solve the equations for each machine and add up the costs.
""";
        part2Solution = """
For part 2, 10,000,000,000,000 is added to the location of each prize. Trying every number of presses would take too long, but
solving the equations takes the same time as part 1. The values have to be `long`.
""";
    }
}
