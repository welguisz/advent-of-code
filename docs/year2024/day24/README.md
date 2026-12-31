# Day 24 Crossed Wires

[Back to Top README file](../../../README.md)

## Overview

* [Puzzle Prompt](https://adventofcode.com/2024/day/24)
* Difficult Level: 9 out of 10
* [Input](https://adventofcode.com/2024/day/24/input): the starting values of the wires, a blank line, and then the gates, like `x00 AND y00 -> z00`
* Skills/Knowledge: Logic gates, Binary adders, Graphs

## Setup

## Parsing
The starting values go in a map. The gates go in another map, using the output wire as the key.

For part 2, a small circuit is made for each output bit. It has the gates that are up to 5 levels behind that output.


## Part 1 Solution:

For part 1, go through the gates and calculate the ones where both inputs are known. Keep going until all of the gates are done.
Then put the bits from the `z` wires together to make the number.


## Part 2 Solution:

For part 2, the gates are supposed to add two numbers, but four pairs of outputs were swapped.

In a correct adder, every bit after the first few has the same gates. In the 5 levels behind each output, there should be 3 `XOR`, 4 `AND` and 2 `OR` gates.

1. Find the first output with a circuit that has the wrong number of gates.
2. Take the wires from that circuit and from the one next to it, and try to swap every pair.
3. Keep the pairs that make both of the circuits correct. If there is more than one, compare the order of the gates in more of the circuits.
4. Swap the pair and look for the next problem.

The answer is the names of the swapped wires in order, joined with commas.


## Times

* Parsing: 3 ms
* Part 1 Solve time: 2 ms
* Part 2 Solve time: 13 ms

## Solutions: 

* Part 1: 60614602965288
* Part 2: cgr,hpc,hwk,qmd,tnt,z06,z31,z37

| | |
|:---|---:|
|[Previous (Year 2024, Day 23)](../../year2024/day23/README.md)|[Next (Year 2024, Day 25)](../../year2024/day25/README.md)|
