# Day 7 Laboratories

[Back to Top README file](../../../README.md)

## Overview

* [Puzzle Prompt](https://adventofcode.com/2025/day/7)
* Difficult Level: 3 out of 10
* [Input](https://adventofcode.com/2025/day/7/input): grid with a starting point (`S`) and splitters (`^`)
* Skills/Knowledge: Grids, Sets, Dynamic programming

## Setup

## Parsing
Find the starting point and put the location of each splitter in a set.

## General approach to both parts
A beam starts at `S` and moves down one row at a time. When it hits a splitter, it becomes two beams, one on the left side and one
on the right side. We only need to know the beams in the current row to get the beams in the next row.


## Part 1 Solution:

For part 1, count how many times a beam is split. The beams in each row are in a set, so two beams that end up in the
same place are only one beam.

```java
                if (!splitters.contains(new Coord2D(i, loc.y))) {
                    nextRow.add(new Coord2D(i,loc.y));
                } else {
                    split++;
                    nextRow.add(new Coord2D(i,loc.y - 1));
                    nextRow.add(new Coord2D(i,loc.y + 1));
                }
```


## Part 2 Solution:

For part 2, count the number of different paths that a particle can take. There are over 221 trillion paths, so we can't follow each one.

Instead, keep the number of paths that reach each location. When paths come together, add their counts. At a splitter,
the count goes to both the left and the right side.

```java
                    counts.merge(thisLoc, counts.get(loc), (a, b) -> a + b);
```

The answer is the sum of the counts in the last row.


## Times

* Parsing: 11 ms
* Part 1 Solve time: 1 ms
* Part 2 Solve time: 8 ms

## Solutions: 

* Part 1: 1690
* Part 2: 221371496188107

| | |
|:---|---:|
|[Previous (Year 2025, Day 6)](../../year2025/day06/README.md)|[Next (Year 2025, Day 8)](../../year2025/day08/README.md)|
