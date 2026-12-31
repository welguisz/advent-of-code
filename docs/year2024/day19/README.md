# Day 19 Linen Layout

[Back to Top README file](../../../README.md)

## Overview

* [Puzzle Prompt](https://adventofcode.com/2024/day/19)
* Difficult Level: 4 out of 10
* [Input](https://adventofcode.com/2024/day/19/input): one line of towel patterns, a blank line, and then the designs to make
* Skills/Knowledge: Recursion, Memoization

## Setup

## Parsing
The towel patterns are on the first line, separated by commas. The designs are after the blank line.

## General approach to both parts
Count the number of ways to make each design. For each towel that matches the start of the design, remove it and count the
ways to make the rest. An empty design can be made in 1 way.

Many designs have the same endings, so the count for each ending is saved in a map.

```java
            if (desiredPattern.startsWith(towelPattern)) {
                possiblePatternCount += createPossibleDesignPatterns(desiredPattern.substring(towelPattern.length()));
            }
```

The counts are calculated while parsing, so almost all of the time for this puzzle is in the parsing time.


## Part 1 Solution:

For part 1, count the designs that can be made in at least 1 way.


## Part 2 Solution:

For part 2, add up the number of ways for all of the designs.


## Times

* Parsing: 77 ms
* Part 1 Solve time: 0 ms
* Part 2 Solve time: 1 ms

## Solutions: 

* Part 1: 216
* Part 2: 603191454138773

| | |
|:---|---:|
|[Previous (Year 2024, Day 18)](../../year2024/day18/README.md)|[Next (Year 2024, Day 20)](../../year2024/day20/README.md)|
