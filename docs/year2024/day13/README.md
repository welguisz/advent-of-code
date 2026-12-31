# Day 13 Claw Contraption

[Back to Top README file](../../../README.md)

## Overview

* [Puzzle Prompt](https://adventofcode.com/2024/day/13)
* Difficult Level: 4 out of 10
* [Input](https://adventofcode.com/2024/day/13/input): groups of three lines with the moves for button A, the moves for button B and the location of the prize
* Skills/Knowledge: Linear equations, Cramer's rule

## Setup

## Parsing
Each group of three lines is one machine. Get the X and Y values from each line.

## General approach to both parts
Each machine is two equations with two unknowns, the number of times to press each button:

* `A.x * a + B.x * b = prize.x`
* `A.y * a + B.y * b = prize.y`

Use determinants to solve for `a`, and then use `a` to find `b`. If either one doesn't divide evenly, the prize can't be won and
the cost is 0. Otherwise, the cost is `3 * a + b`.


## Part 1 Solution:

For part 1, solve the equations for each machine and add up the costs.


## Part 2 Solution:

For part 2, 10,000,000,000,000 is added to the location of each prize. Trying every number of presses would take too long, but
solving the equations takes the same time as part 1. The values have to be `long`.


## Times

* Parsing: 3 ms
* Part 1 Solve time: 1 ms
* Part 2 Solve time: 0 ms

## Solutions: 

* Part 1: 30973
* Part 2: 95688837203288

| | |
|:---|---:|
|[Previous (Year 2024, Day 12)](../../year2024/day12/README.md)|[Next (Year 2024, Day 14)](../../year2024/day14/README.md)|
