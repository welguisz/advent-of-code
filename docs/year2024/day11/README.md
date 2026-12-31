# Day 11 Plutonian Pebbles

[Back to Top README file](../../../README.md)

## Overview

* [Puzzle Prompt](https://adventofcode.com/2024/day/11)
* Difficult Level: 3 out of 10
* [Input](https://adventofcode.com/2024/day/11/input): one line of numbers, where each number is a stone
* Skills/Knowledge: Counting, Maps

## Setup

## Parsing
Split the line on the spaces.

## General approach to both parts
The order of the stones doesn't matter, and stones with the same number always change in the same way. So keep a map with
the number on the stone and how many of those stones there are.

For each blink, apply the rules once for each different number and add the count to the new numbers.

```java
                for (Long st : nextStones) {
                    nextCount.put(st, nextCount.getOrDefault(st, 0L) + e.getValue());
                }
```


## Part 1 Solution:

For part 1, blink 25 times and add up the counts.


## Part 2 Solution:

For part 2, blink 75 times. There are over 233 trillion stones at the end, so they could never be kept in a list. With the map,
there is one entry for each different number.


## Times

* Parsing: 1 ms
* Part 1 Solve time: 2 ms
* Part 2 Solve time: 31 ms

## Solutions: 

* Part 1: 194782
* Part 2: 233007586663131

| | |
|:---|---:|
|[Previous (Year 2024, Day 10)](../../year2024/day10/README.md)|[Next (Year 2024, Day 12)](../../year2024/day12/README.md)|
