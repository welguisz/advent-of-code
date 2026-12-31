# Day 17 Chronospatial Computer

[Back to Top README file](../../../README.md)

## Overview

* [Puzzle Prompt](https://adventofcode.com/2024/day/17)
* Difficult Level: 7 out of 10
* [Input](https://adventofcode.com/2024/day/17/input): the values of three registers and a program, which is a list of numbers from 0 to 7
* Skills/Knowledge: Simulation, Bit manipulation, Working backward

## Setup

## Parsing
Read the three registers and the list of instructions.

## General approach to both parts
Run the program. Each instruction is an opcode and an operand. Dividing by a power of 2 is the same as shifting to the right.


## Part 1 Solution:

For part 1, run the program and join the output with commas.


## Part 2 Solution:

For part 2, find the smallest value for register A that makes the program print a copy of itself. The answer has 14 digits,
so trying every value would take too long.

In my program, A is shifted by 3 bits each time through the loop and one number is printed. So the output has one number for every 3 bits of A,
and the last number depends only on the highest 3 bits.

1. Start with the highest 3 bits and try the values from 0 to 7.
2. Keep the ones where the end of the output matches the end of the program.
3. For each of these, try the next 3 bits, and match one more number.

After 16 rounds, the answer is the smallest value that is left.


## Times

* Parsing: 1 ms
* Part 1 Solve time: 0 ms
* Part 2 Solve time: 7 ms

## Solutions: 

* Part 1: 7,1,5,2,4,0,7,6,1
* Part 2: 37222273957364

| | |
|:---|---:|
|[Previous (Year 2024, Day 16)](../../year2024/day16/README.md)|[Next (Year 2024, Day 18)](../../year2024/day18/README.md)|
