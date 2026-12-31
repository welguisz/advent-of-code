# Day 21 Keypad Conundrum

[Back to Top README file](../../../README.md)

## Overview

* [Puzzle Prompt](https://adventofcode.com/2024/day/21)
* Difficult Level: 8 out of 10
* [Input](https://adventofcode.com/2024/day/21/input): lines with the codes to type, like `029A`
* Skills/Knowledge: Recursion, Memoization, Permutations

## Setup

## Parsing
No parsing is needed. Each line is a code.

## General approach to both parts
A robot types the code, another robot controls that robot, and so on. Each button that is pressed on one keypad turns into a list of buttons on the next one.

For each move from one button to the next:

1. Find all of the orders for the arrows. Remove the ones that go over the gap in the keypad.
2. For each order, find how many buttons the next robot has to press.
3. Use the smallest one.

Every list of moves ends with `A`, so each robot starts and ends on `A`. This means that each list can be calculated by itself, and
the result can be saved. The key is the list of buttons and the level of the robot.


## Part 1 Solution:

For part 1, there are 2 robots with directional keypads. Multiply the length by the number in the code and add up the results.


## Part 2 Solution:

For part 2, there are 25 robots. The length is too large to build the list of buttons, but only the length is needed.
With memoization, this takes about the same time as part 1.


## Times

* Parsing: 0 ms
* Part 1 Solve time: 22 ms
* Part 2 Solve time: 5 ms

## Solutions: 

* Part 1: 128962
* Part 2: 159684145150108

| | |
|:---|---:|
|[Previous (Year 2024, Day 20)](../../year2024/day20/README.md)|[Next (Year 2024, Day 22)](../../year2024/day22/README.md)|
