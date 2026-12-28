# Day 9 Movie Theater

[Back to Top README file](../../../README.md)

## Overview

* [Puzzle Prompt](https://adventofcode.com/2025/day/9)
* Difficult Level: 6 out of 10
* [Input](https://adventofcode.com/2025/day/9/input): lines of `x,y` for the location of each red tile
* Skills/Knowledge: Geometry, Point in polygon, Ray casting

## Setup

## Parsing
Each line is turned into a `Coord2D`.

## General approach to both parts
Choose two red tiles to be the opposite corners of a rectangle and find the largest area. The tiles in the corners are
included, so 1 is added to each side.

```java
        return (long) (abs(a.x - b.x) + 1) * (abs(a.y - b.y) + 1);
```


## Part 1 Solution:

For part 1, any two red tiles can be used, so check every pair.

### My original solution
Make a list of every pair and then go through the list to find the largest area. This took 21 ms.

### What Claude helped with
Calculate the area inside of the loop, so the list of pairs isn't needed. It now takes about 7 ms.


## Part 2 Solution:

For part 2, the red tiles are connected in order to make a loop. The rectangle has to stay inside of the loop.

### My original solution
For every pair, check that the corners are inside of the polygon and that the sides of the rectangle don't cross the sides
of the polygon. Then calculate the area. This took 343 ms.

### What Claude helped with
Claude suggested two changes:

* **Check the area first.** If the area is not larger than the best one so far, skip the pair. Most pairs never need the polygon check.
* **Use a simpler check.** All of the sides are horizontal or vertical. The rectangle is inside of the loop if no side of the
  loop goes through the inside of the rectangle and the center of the rectangle is inside of the loop.

```java
            if (area <= best) continue;
```

The center is found with ray casting. Everything is doubled, so the center doesn't need a fraction.

Claude also found a hidden bug in my original check. It could accept a rectangle that covers a U-shaped notch in the loop. It didn't change
the answer for my input, but it could be wrong for other shapes.

It now runs in about 44 ms.


## Times

* Parsing: 1 ms
* Part 1 Solve time: 6 ms
* Part 2 Solve time: 43 ms

## Solutions: 

* Part 1: 4729332959
* Part 2: 1474477524

| | |
|:---|---:|
|[Previous (Year 2025, Day 8)](../../year2025/day08/README.md)|[Next (Year 2025, Day 10)](../../year2025/day10/README.md)|
