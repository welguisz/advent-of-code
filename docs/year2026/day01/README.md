# Day 1 Dusty Shed

[Back to Top README file](../../../README.md)

## Overview

* [Puzzle Prompt](https://adventofcode.com/2026/day/1)
* Difficult Level: 1 out of 10
* [Input](https://adventofcode.com/2026/day/1/input): list of numbers, one per line
* Skills/Knowledge: Counting, groupingBy, PriorityQueue

## Setup

## Parsing
Each line is a number, so parsing is just `Long.parseLong` on every line.

## General approach to both parts
Count how many times each number appears, put the counts in a PriorityQueue, and multiply the
first three numbers that come out. The only difference between the two parts is the sort order,
so I pass in a multiplier that flips the comparator.


## Part 1 Solution:

For part 1, use a multiplier of 1 so that the most common numbers come out first.

```java
        Map<Long, Long> countingDigits = values.stream().collect(Collectors.groupingBy(Long::valueOf, Collectors.counting()));
        PriorityQueue<Pair<Long,Long>> queue = new PriorityQueue<>((o1, o2) -> multiplier * Long.compare(o2.getRight(), o1.getRight()));
        countingDigits.forEach((k,v) -> queue.add(new ImmutablePair<>(k, v)));

        List<Long> top3 = IntStream.range(0,3).mapToObj(i -> queue.poll().getLeft()).collect(Collectors.toList());
        return top3.stream().reduce(1L, (a,b) -> a*b);
```


## Part 2 Solution:

For part 2, use a multiplier of -1 so that the least common numbers come out first.

```java
        return solutionPart1(values, -1);
```


## Times

* Parsing: 7 ms
* Part 1 Solve time: 8 ms
* Part 2 Solve time: 1 ms

## Solutions: 

* Part 1: 225441216
* Part 2: 62025920

| | |
|:---|---:|
|[Previous (Year 2025, Day 25)](../../year2025/day25/README.md)|[Next (Year 2026, Day 2)](../../year2026/day02/README.md)|
