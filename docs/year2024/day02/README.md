# Day 2 Red-Nosed Reports

[Back to Top README file](../../../README.md)

## Overview

* [Puzzle Prompt](https://adventofcode.com/2024/day/2)
* Difficult Level: 3 out of 10
* [Input](https://adventofcode.com/2024/day/2/input): lines of numbers, where each line is a report
* Skills/Knowledge: Lists, Differences

## Setup

## Parsing
Each line is turned into a list of integers.

## General approach to both parts
Look at the differences between the numbers that are next to each other. A report is safe if all of the differences
have the same sign and are between 1 and 3 in size.


## Part 1 Solution:

For part 1, count the reports that are safe.


## Part 2 Solution:

For part 2, a report is also safe if removing one number makes it safe. Reports that were safe in part 1 are still safe,
so only the other ones have to be checked.

The simple way is to remove each number and check again. That is still in the code as `safePart2`. The one that is used,
`elegantSafePart2`, goes through the differences only once:

1. Count the positive, negative and zero differences to find out if the report is going up or down.
2. Removing a number combines two differences into one. When a difference is not allowed, the next one has to make up for it.
3. If this happens a second time, the report is not safe.

The first difference is special, since either the first or the second number could be the one to remove.


## Times

* Parsing: 10 ms
* Part 1 Solve time: 5 ms
* Part 2 Solve time: 6 ms

## Solutions: 

* Part 1: 686
* Part 2: 717

| | |
|:---|---:|
|[Previous (Year 2024, Day 1)](../../year2024/day01/README.md)|[Next (Year 2024, Day 3)](../../year2024/day03/README.md)|
