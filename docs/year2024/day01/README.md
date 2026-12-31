# Day 1 Historian Hysteria

[Back to Top README file](../../../README.md)

## Overview

* [Puzzle Prompt](https://adventofcode.com/2024/day/1)
* Difficult Level: 1 out of 10
* [Input](https://adventofcode.com/2024/day/1/input): lines with two numbers separated by spaces
* Skills/Knowledge: Sorting, Counting

## Setup

## Parsing
Split each line on the spaces. The first numbers go in the left list and the second numbers go in the right list.


## Part 1 Solution:

For part 1, sort both lists. Then add up the differences between the numbers that are in the same position.


## Part 2 Solution:

For part 2, each number on the left is multiplied by how many times it is in the right list. Count the numbers in the right
list once and keep the counts in a map, so each number on the left is only one lookup.

```java
        Map<Integer, Long> counter = right.stream().collect(Collectors.groupingBy(key -> key, Collectors.counting()));
        return left.stream().map(l -> l * counter.getOrDefault(l, 0L)).mapToLong(l -> l).sum();
```


## Times

* Parsing: 19 ms
* Part 1 Solve time: 4 ms
* Part 2 Solve time: 6 ms

## Solutions: 

* Part 1: 1660292
* Part 2: 22776016

| | |
|:---|---:|
|[Previous (Year 2023, Day 25)](../../year2023/day25/README.md)|[Next (Year 2024, Day 2)](../../year2024/day02/README.md)|
