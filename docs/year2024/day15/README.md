# Day 15 Warehouse Woes

[Back to Top README file](../../../README.md)

## Overview

* [Puzzle Prompt](https://adventofcode.com/2024/day/15)
* Difficult Level: 5 out of 10
* [Input](https://adventofcode.com/2024/day/15/input): grid with a robot (`@`), boxes (`O`) and walls (`#`), a blank line, and then the moves
* Skills/Knowledge: Grids, Simulation, Breadth first search

## Setup

## Parsing
The grid is above the blank line. Below it, each character is a move for the robot.

## General approach to both parts
For each move, find everything that would be pushed. Start with the space in front of the robot. If there is a box, add the space in front of the box, and so on.

* If any of these is a wall, nothing moves.
* If not, clear all of the spaces and put everything back one space over.

The answer is the sum of `100 * row + column` for each box.


## Part 1 Solution:

For part 1, each box is one space wide, so only one line of boxes can be pushed.


## Part 2 Solution:

For part 2, everything except the robot is twice as wide, and a box is `[]`. When one half of a box is pushed, the other
half has to be added too. This means that one box can push two boxes when moving up or down.

Everything that is touched is kept in a map, so each space is only checked once.


## Times

* Parsing: 2 ms
* Part 1 Solve time: 22 ms
* Part 2 Solve time: 21 ms

## Solutions: 

* Part 1: 1360570
* Part 2: 1381446

| | |
|:---|---:|
|[Previous (Year 2024, Day 14)](../../year2024/day14/README.md)|[Next (Year 2024, Day 16)](../../year2024/day16/README.md)|
