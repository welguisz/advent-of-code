# Day 10 Factory

[Back to Top README file](../../../README.md)

## Overview

* [Puzzle Prompt](https://adventofcode.com/2025/day/10)
* Difficult Level: 8 out of 10
* [Input](https://adventofcode.com/2025/day/10/input): lines with the lights `[.##.]`, the buttons `(1,3)` and the joltage requirements `{3,5,4,7}` for each machine
* Skills/Knowledge: Bitmasks, XOR, Recursion

## Setup

## Parsing
Each line is one machine. The lights are between `[` and `]`, each button is in `(` and `)`, and the joltage requirements are between `{` and `}`.

## General approach to both parts
Find the fewest button presses for each machine and add them up. The lights and the buttons are turned into bitmasks,
where each bit is a light. Pressing a button is an XOR.


## Part 1 Solution:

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


## Part 2 Solution:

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


## Times

* Parsing: 8 ms
* Part 1 Solve time: 10 ms
* Part 2 Solve time: 51 ms

## Solutions: 

* Part 1: 527
* Part 2: 19810

| | |
|:---|---:|
|[Previous (Year 2025, Day 9)](../../year2025/day09/README.md)|[Next (Year 2025, Day 11)](../../year2025/day11/README.md)|
