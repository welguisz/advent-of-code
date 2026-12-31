# Day 7 Bridge Repair

[Back to Top README file](../../../README.md)

## Overview

* [Puzzle Prompt](https://adventofcode.com/2024/day/7)
* Difficult Level: 4 out of 10
* [Input](https://adventofcode.com/2024/day/7/input): lines with a total and then a list of numbers, like `190: 10 19`
* Skills/Knowledge: Working backward, Breadth first search

## Setup

## Parsing
Split each line on the `:`. The left side is the total and the right side is a list of numbers.

## General approach to both parts
Find out if the total can be made by putting operators between the numbers. Instead of starting from the first number,
start with the total and work backward from the last number:

* **Add:** subtract the number, if the result is not negative.
* **Multiply:** divide by the number, but only if it divides evenly.

Going backward removes most of the choices early, since many totals don't divide evenly. The forward version is
still in the code as `validEquationPart1_l2R`.


## Part 1 Solution:

For part 1, use add and multiply. The equation is valid if one of the values that is left is the first number.


## Part 2 Solution:

For part 2, there is a third operator that joins two numbers together. Going backward, the total has to end with the digits of
the number, and those digits are removed.

Equations that were valid in part 1 are still valid, so only the other ones are checked. Then the answer from part 1 is added.


## Times

* Parsing: 12 ms
* Part 1 Solve time: 4 ms
* Part 2 Solve time: 8 ms

## Solutions: 

* Part 1: 4122618559853
* Part 2: 227615740238334

| | |
|:---|---:|
|[Previous (Year 2024, Day 6)](../../year2024/day06/README.md)|[Next (Year 2024, Day 8)](../../year2024/day08/README.md)|
