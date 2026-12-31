# Day 3 Mull It Over

[Back to Top README file](../../../README.md)

## Overview

* [Puzzle Prompt](https://adventofcode.com/2024/day/3)
* Difficult Level: 2 out of 10
* [Input](https://adventofcode.com/2024/day/3/input): lines of corrupted text with instructions like `mul(2,4)`
* Skills/Knowledge: Regular expressions

## Setup

## Parsing
No parsing is needed. Regular expressions find the instructions in the text.


## Part 1 Solution:

For part 1, find every `mul(a,b)`, where both numbers have 1 to 3 digits. Multiply the numbers and add up the results.


## Part 2 Solution:

For part 2, the regular expression also finds `do()` and `don't()`. Keep a flag that is turned on by `do()` and off by `don't()`,
and only multiply when the flag is on.

The flag has to be kept from one line to the next, since the input is really one long program.


## Times

* Parsing: 1 ms
* Part 1 Solve time: 3 ms
* Part 2 Solve time: 2 ms

## Solutions: 

* Part 1: 175700056
* Part 2: 71668682

| | |
|:---|---:|
|[Previous (Year 2024, Day 2)](../../year2024/day02/README.md)|[Next (Year 2024, Day 4)](../../year2024/day04/README.md)|
