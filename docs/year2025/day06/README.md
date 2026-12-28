# Day 6 Trash Compactor

[Back to Top README file](../../../README.md)

## Overview

* [Puzzle Prompt](https://adventofcode.com/2025/day/6)
* Difficult Level: 3 out of 10
* [Input](https://adventofcode.com/2025/day/6/input): math problems written side by side in columns, with the operators (`+` or `*`) on the last line
* Skills/Knowledge: Text parsing, Grids

## Setup

## Parsing
Turn the lines into a grid of characters. The spaces have to be kept, since part 2 depends on the column of each digit.

## General approach to both parts
Each problem is a group of numbers with one operator under it. Collect the numbers for each problem in a map, using
the number of the problem as the key. Then add or multiply the numbers and sum all of the results.


## Part 1 Solution:

For part 1, the numbers are read normally, from left to right. Go through each row and build the numbers one digit at a time.
A space ends the number, and the next number in that row belongs to the next problem.


## Part 2 Solution:

For part 2, the numbers are read from top to bottom, so each column is a number. Go through the grid by column instead of by row.

* The operator is under the first column of each problem, so finding an operator starts a new problem.
* A column with only spaces separates two problems.

The puzzle reads the columns from right to left. We can go from left to right, since the order doesn't matter
when adding or multiplying.


## Times

* Parsing: 1 ms
* Part 1 Solve time: 4 ms
* Part 2 Solve time: 7 ms

## Solutions: 

* Part 1: 4722948564882
* Part 2: 9581313737063

| | |
|:---|---:|
|[Previous (Year 2025, Day 5)](../../year2025/day05/README.md)|[Next (Year 2025, Day 7)](../../year2025/day07/README.md)|
