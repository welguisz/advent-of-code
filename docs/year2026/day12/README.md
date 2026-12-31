# Day 12 Unfathomable Workshop

[Back to Top README file](../../../README.md)

## Overview

* [Puzzle Prompt](https://adventofcode.com/2026/day/12)
* Difficult Level: 7 out of 10
* [Input](https://adventofcode.com/2026/day/12/input): 36 rooms, each with a grid of room names (recursive) and a maze (mundane)
* Skills/Knowledge: Recursion, Memoization, Dijkstra, Breadth First Search

## Setup

## Parsing
The rooms are separated by two blank lines. Each room has a name, a recursive grid and a mundane grid.

## How the rooms work
At level 0, a room is a normal maze. At any higher level, every cell in the room is another room that is one level
lower. We start in room `T` at level 9, enter from the left side, and need the least number of steps to leave from the right side.


## Part 1 Solution:

### My original solution
The same rooms show up many times at each level, so I used memoization. If we enter room `T` at level 3 at (0,3), the result is saved.
The next time we enter room `T` at level 3 at (0,3), we already have the answer.

```java
    public record MemoizationKey(char room, int level, Coord2D inputCoordinate, char direction) {}
```

Each saved result was a list of the ways out of the room and the number of steps for each one. This took 132 ms.

### What Claude helped with
The memoization stayed, but Claude noticed that every room has exactly four doors, one in the middle of each side. So a room at
a given level is just a small table with the cost from each door to the other doors.

```java
    long[] doorCost(char room, int level, int in) {
        long[] cost = doorCosts[level][room][in];
        if (cost == null) {
            cost = (level == 0) ? mundaneCost(room, in) : recursiveCost(room, level, in);
            doorCosts[level][room][in] = cost;
        }
        return cost;
    }
```

The doors are numbered up, down, left, right, so `d ^ 1` is the opposite door. Leaving a room by the right door means entering the next
one by the left door. The search looks at about the same number of states as before, but each state is now an `int` instead of
several objects, and most of the code for the edges of the rooms is gone.

It now runs in about 35 ms.


## Part 2 Solution:

There is no code for part 2. `solutionPart2` only returns 0.


## Times

* Parsing: 6 ms
* Part 1 Solve time: 47 ms
* Part 2 Solve time: 0 ms

## Solutions: 

* Part 1: 997688867113974
* Part 2: 0

| | |
|:---|---:|
|[Previous (Year 2026, Day 11)](../../year2026/day11/README.md)|[Next (Year 2026, Day 13)](../../year2026/day13/README.md)|
