# Day 9 Peaceful Parlor

[Back to Top README file](../../../README.md)

## Overview

* [Puzzle Prompt](https://adventofcode.com/2026/day/9)
* Difficult Level: 6 out of 10
* [Input](https://adventofcode.com/2026/day/9/input): grid of pipe pieces (`|`, `-`, `F`, `7`, `L`, `J`), walls (`#`) and unknown pieces (`.`)
* Skills/Knowledge: Bitmasks, Constraint propagation, Backtracking, Path tracking

## Setup

## General approach to both parts
The pieces have to make one loop that goes through every cell that is not a wall. Some of the pieces are
given and we have to work out the rest. Each piece has a cost, which is multiplied by a value that comes from its position.


## Part 1 Solution:

For part 1, look at the neighbors of each unknown cell. If only one piece fits, place it. Keep going until nothing new can be placed.

### My original solution
Each piece had a map with the characters that are allowed on each side. For every unknown cell, I made a map of its neighbors
and checked it against all six pieces with streams. This took 229 ms.

### What Claude helped with
Claude suggested bitmasks. Each direction is a bit and each piece is the two directions it connects to. The neighbors tell us
which directions **must** connect and which **must not**, so checking a piece is two bit operations.

```java
            fits[i] = ((MASKS[i] & must) == must) && ((MASKS[i] & mustNot) == 0);
```

It now runs in about 10 ms.


## Part 2 Solution:

### My original solution
After part 1, there were still 1,901 unknown cells. I used backtracking with a stack:

1. Find a nearby cell with the fewest pieces that fit and try one of them.
2. Fill in every cell that now has only one choice.
3. If a cell has no choices or a loop closes too early, undo it and try the next piece.

This took 326 ms.

### What Claude helped with
Claude suggested tracking the edges between cells (on, off or unknown) instead of whole pieces. Two rules are repeated until nothing changes:

* **Cell rule:** if every piece that still fits uses an edge, turn it on. If none of them use it, turn it off.
* **No early loops:** if two cells next to each other are the two ends of the same path, then the edge between them has to be
  off, unless it is the last edge.

The second rule is the key. With both rules, my input is solved without any guessing, so all of the backtracking code is gone.

There is no need to walk the path to find its other end. Each end keeps track of the other one, and they are
updated when two paths are joined.

```java
        int endA = end[cell];
        int endB = end[other];
        if (endA != other) {
            end[endA] = endB;
            end[endB] = endA;
        }
```

If the rules ever stop before the loop is done, the code throws an exception instead of returning a wrong answer.
It now runs in about 20 ms.


## Times

* Parsing: 2 ms
* Part 1 Solve time: 10 ms
* Part 2 Solve time: 20 ms

## Solutions: 

* Part 1: 8028864417
* Part 2: 8755174052

| | |
|:---|---:|
|[Previous (Year 2026, Day 8)](../../year2026/day08/README.md)|[Next (Year 2026, Day 10)](../../year2026/day10/README.md)|
