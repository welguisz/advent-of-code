# Day 6 Obscured Airfield

[Back to Top README file](../../../README.md)

## Overview

* [Puzzle Prompt](https://adventofcode.com/2026/day/6)
* Difficult Level: 4 out of 10
* [Input](https://adventofcode.com/2026/day/6/input): lines with a number and the numbers next to it, like `1359-491,1083,1412`
* Skills/Knowledge: Graphs, Breadth First Search, Grid transformations

## Setup

## Parsing
Each line gives a number and some of its neighbors. Save the connection in both directions so that every
number knows all of its neighbors.

## Rebuilding the grid
The numbers make a square grid, and the number of neighbors tells us where a number can be:

* 2 neighbors: a corner
* 3 neighbors: an edge
* 4 neighbors: inside the grid

Start with any corner, call it (0,0), and do a BFS from there. If a number is next to two numbers that have
already been placed, then its location is the largest row and largest column of the two.

```java
                Coord2D nextPlacement = new Coord2D(Math.max(location1.x, location2.x), Math.max(location1.y, location2.y));
```


## Part 1 Solution:

Once the grid is built, part 1 is the number in the middle.

```java
        int half = length / 2;
        return grid[half][half];
```


## Part 2 Solution:

We picked any corner as (0,0), so our grid could be flipped or turned compared to the real one. For part 2, we know
where 1, 2 and 3 really are. Transform the grid until all three are off by the same amount. That amount
is how far our grid is shifted from the real one.

Then find 2026 in our grid and shift it by the same amount.

```java
        return location2026.add(diff1);
```


## Times

* Parsing: 16 ms
* Part 1 Solve time: 0 ms
* Part 2 Solve time: 2 ms

## Solutions: 

* Part 1: 1533
* Part 2: [44,37]

| | |
|:---|---:|
|[Previous (Year 2026, Day 5)](../../year2026/day05/README.md)|[Next (Year 2026, Day 7)](../../year2026/day07/README.md)|
