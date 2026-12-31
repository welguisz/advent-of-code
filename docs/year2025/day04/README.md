# Day 4 Printing Department

[Back to Top README file](../../../README.md)

## Overview

* [Puzzle Prompt](https://adventofcode.com/2025/day/4)
* Difficult Level: 3 out of 10
* [Input](https://adventofcode.com/2025/day/4/input): grid with rolls of paper (`@`) and empty spaces (`.`)
* Skills/Knowledge: Grids, Neighbor counting, Queue

## Setup

## Parsing
Turn the lines into a grid and count the rolls in the 8 spaces around each roll. Empty spaces start at 1000 so that they are
never counted as a roll that can be removed.

## General approach to both parts
A roll can be removed if there are fewer than 4 rolls around it.


## Part 1 Solution:

For part 1, count the rolls that can be removed.

### My original solution
Keep a set of `Coord2D` for the rolls. For each roll, build its 8 neighbors with a stream and count the ones that are in the set.
This took 17 ms.

### What Claude helped with
Claude suggested storing the number of neighbors for each roll. The counting is done while parsing, so part 1 only has to
count the values that are less than 4. It now takes about 1 ms.


## Part 2 Solution:

For part 2, removing a roll can make other rolls removable. Keep going until no more rolls can be removed and count them.

### My original solution
Check every roll, remove the ones that have fewer than 4 neighbors and then check every roll again. Stop when nothing was removed.
This took 166 ms.

### What Claude helped with
Removing a roll only changes the 8 spaces around it, so there is no need to check every roll again. Put the removable rolls
in a queue. When a roll is removed, subtract 1 from each of its neighbors.

```java
                    if (--neighbors[r][c] == 3) toRemove.add(new int[]{r, c});
```

A roll is only added when its count goes from 4 to 3. That happens once, so a roll is never added twice.

It now runs in about 5 ms.


## Times

* Parsing: 6 ms
* Part 1 Solve time: 0 ms
* Part 2 Solve time: 4 ms

## Solutions: 

* Part 1: 1523
* Part 2: 9290

| | |
|:---|---:|
|[Previous (Year 2025, Day 3)](../../year2025/day03/README.md)|[Next (Year 2025, Day 5)](../../year2025/day05/README.md)|
