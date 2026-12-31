# Day 18 RAM Run

[Back to Top README file](../../../README.md)

## Overview

* [Puzzle Prompt](https://adventofcode.com/2024/day/18)
* Difficult Level: 4 out of 10
* [Input](https://adventofcode.com/2024/day/18/input): lines of `x,y` for the location of each falling byte
* Skills/Knowledge: Breadth first search, Binary search

## Setup

## Parsing
Each line is turned into a `Coord2D`. The order of the lines matters, since it is the order that the bytes fall.


## Part 1 Solution:

For part 1, find the shortest path from the top left to the bottom right after 1024 bytes have fallen.

### My original solution
Use a priority queue with a class for the state. The bytes were in a list, and every step checked if the next location was in that list.
This took 25 ms.

### What Claude helped with
Claude gave me hints and I wrote the code:

* Every step costs 1, so a normal queue gives the same order as a priority queue.
* One array of integers has everything. A value of -1 is a byte or the border, 0 has not been reached, and anything else is the number of steps.

```java
                if (state[nextState] != 0) continue;
                state[nextState] = step + 1;
                queue.add(nextState);
```

It now runs in about 1 ms.


## Part 2 Solution:

For part 2, find the first byte that blocks the way to the end.

Once the way is blocked, it stays blocked. This means that a binary search can be used, so it only takes about 12 searches for the 3,450 bytes.

### What Claude helped with
The binary search didn't change, but each search uses the new code from part 1. This went from 58 ms to about 5 ms.


## Times

* Parsing: 2 ms
* Part 1 Solve time: 2 ms
* Part 2 Solve time: 5 ms

## Solutions: 

* Part 1: 294
* Part 2: [31,22]

| | |
|:---|---:|
|[Previous (Year 2024, Day 17)](../../year2024/day17/README.md)|[Next (Year 2024, Day 19)](../../year2024/day19/README.md)|
