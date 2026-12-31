# Day 25 Code Chronicle

[Back to Top README file](../../../README.md)

## Overview

* [Puzzle Prompt](https://adventofcode.com/2024/day/25)
* Difficult Level: 2 out of 10
* [Input](https://adventofcode.com/2024/day/25/input): groups of 7 lines, where each group is a key or a lock
* Skills/Knowledge: Bitmasks

## Setup

## Parsing
If the first row of a group is `#####`, then it is a lock. If not, it is a key.

Each key and lock is packed into a `long`, where each bit is a cell. The first and last rows are skipped, since they can never overlap. This leaves 25 bits.


## Part 1 Solution:

For part 1, count the pairs of keys and locks that fit together without any overlap.

### My original solution
Each key and lock was a map of `Coord2D`, and every cell was compared. There are 250 keys and 250 locks, so this was done 62,500 times and took 90 ms.

### What Claude helped with
I had the idea of packing information into a `long`, and Claude's hint was that all of the cells in a key or a lock fit in one.
An `&` finds the cells that are in both. If the result is 0, the key fits.

```java
        long andResult = key & lock;
        return andResult == 0l;
```

My first try used XNOR, which doesn't work, because it also gives a 1 when both of the bits are 0. It now runs in about 2 ms.


## Part 2 Solution:

There is no puzzle to solve for part 2. It is unlocked by getting all of the other stars for the year.


## Times

* Parsing: 3 ms
* Part 1 Solve time: 2 ms
* Part 2 Solve time: 0 ms

## Solutions: 

* Part 1: 3307
* Part 2: Press link to complete.

| | |
|:---|---:|
|[Previous (Year 2024, Day 24)](../../year2024/day24/README.md)|[Next (Year 2025, Day 1)](../../year2025/day01/README.md)|
