# Day 11 Sprawling Warehouse

[Back to Top README file](../../../README.md)

## Overview

* [Puzzle Prompt](https://adventofcode.com/2026/day/11)
* Difficult Level: 4 out of 10
* [Input](https://adventofcode.com/2026/day/11/input): instructions like `acc = acc + 5 if acc < 10` or `acc = 7 - acc`
* Skills/Knowledge: Regex, Intervals, Working backwards

## Setup

## General approach to both parts
There is one value, `acc`. Each instruction either adds a number to it or subtracts it from a number. Some of the instructions only run
if `acc` is greater than or less than a number.


## Part 1 Solution:

For part 1, start with 2026 and run the instructions.


## Part 2 Solution:

For part 2, count how many starting values end at 2026. There are far too many values to try, so work backwards with
ranges. Start at the last instruction with the range that only has 2026 in it, `[2026, 2027)`. For each instruction, find the
ranges that `acc` could have been in before it ran.

* `acc + n`: subtract `n` from both ends of the range.
* `n - acc`: this flips the range, so the ends trade places.
* With an `if`: on the side where the condition is true, use the reversed ranges. On the other side, the
  instruction did not run, so keep the ranges as they are. Cut both at the number in the condition.

The ranges are saved as a list of start, end, start, end. At the end, add up the sizes of all of the ranges.

```java
        for (int i = 1; i < values.length; i+=2) {
            acc += values[i];
        }
        for (int i = 0; i < values.length; i+=2) {
            acc -= values[i];
        }
```


## Times

* Parsing: 1 ms
* Part 1 Solve time: 3 ms
* Part 2 Solve time: 121 ms

## Solutions: 

* Part 1: 98474715
* Part 2: 205496404231424

| | |
|:---|---:|
|[Previous (Year 2026, Day 10)](../../year2026/day10/README.md)|[Next (Year 2026, Day 12)](../../year2026/day12/README.md)|
