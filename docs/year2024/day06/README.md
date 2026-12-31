# Day 6 Guard Gallivant

[Back to Top README file](../../../README.md)

## Overview

* [Puzzle Prompt](https://adventofcode.com/2024/day/6)
* Difficult Level: 6 out of 10
* [Input](https://adventofcode.com/2024/day/6/input): grid with a guard (`^`), obstacles (`#`) and empty spaces (`.`)
* Skills/Knowledge: Grids, Simulation, Packing state into an int, Loop detection

## Setup

## Parsing
Turn the lines into a grid and put a border of `@` around it. When the guard gets to the border, the guard has left the grid.

## General approach to both parts
The guard walks straight and turns right at an obstacle. The row, column and direction are packed into one number:

```java
                        start = (r * cols + c) * 4 + p;
```


## Part 1 Solution:

For part 1, count the cells that the guard visits before leaving the grid. The path is also saved in order for part 2.


## Part 2 Solution:

For part 2, count the places where one new obstacle makes the guard walk in a loop. Only the cells on the guard's path
need to be checked, since an obstacle anywhere else would never be hit.

### My original solution
Put an obstacle on each cell of the path, and start walking from the spot right before it. If the guard is in the same place
with the same direction again, it is a loop. The grid was a map of `Coord2D`, and the places were kept in sets of pairs.
This took 586 ms.

### What Claude helped with
Claude gave me hints and I wrote the code:

* **Use numbers and arrays.** A place with a direction is one number, so there are no objects to create and no hashing.
* **Don't repeat work that only part 1 needs.** Part 2 doesn't need the path or the number of cells.
* **Use one array for all of the walks.** Instead of true or false, `lastGuard` stores the number of the last walk that was there.
  Each walk has a new number, so the array never has to be cleared.

```java
            if (lastGuard[current] == currentGuard) {
                return -1L;
            }
            lastGuard[current] = currentGuard;
```

Claude also found a hidden bug in my original solution. An obstacle can't be put where the guard starts, but my code could do that if the path
crossed the start again. It didn't change the answer for my input. The fix is to add the starting cell to `alreadyVisited` before the loop.

It now runs in 30 to 45 ms.


## Times

* Parsing: 5 ms
* Part 1 Solve time: 0 ms
* Part 2 Solve time: 44 ms

## Solutions: 

* Part 1: 4711
* Part 2: 1562

| | |
|:---|---:|
|[Previous (Year 2024, Day 5)](../../year2024/day05/README.md)|[Next (Year 2024, Day 7)](../../year2024/day07/README.md)|
