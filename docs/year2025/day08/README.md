# Day 8 Playground

[Back to Top README file](../../../README.md)

## Overview

* [Puzzle Prompt](https://adventofcode.com/2025/day/8)
* Difficult Level: 5 out of 10
* [Input](https://adventofcode.com/2025/day/8/input): lines of `x,y,z` for the location of each junction box
* Skills/Knowledge: Union-find, Priority queue, Prim's algorithm

## Setup

## Parsing
Each line is turned into a `Coord3D`.

## General approach to both parts
Junction boxes are connected in order of distance, starting with the closest pair. Boxes that are connected are in the same circuit.
There is no need for the square root, since the squared distances are in the same order.


## Part 1 Solution:

For part 1, make the 1000 shortest connections and multiply the sizes of the three largest circuits.

### My original solution
Make a list of every pair of boxes, sort it by distance and join the first 1000 pairs with union-find. With 1000 boxes, there are
about 500,000 pairs. Making and sorting them took 187 ms, which was counted as parsing time.

### What Claude helped with
The order of the 1000 connections doesn't matter, so the full list doesn't need to be sorted. Claude suggested keeping only
the 1000 shortest in a priority queue, with the longest one on top. When there are more than 1000, remove the top one.

The distance and both boxes are packed into one `long`, so no objects are needed for the pairs. The distance is the
highest part, so comparing two of these numbers compares the distances first.

```java
                long edge = distance(i, j) * n * n + i * n + j;
```

Union-find also uses box numbers in an array instead of a map of `Coord3D`. Parsing now takes about 3 ms and part 1 about 13 ms.


## Part 2 Solution:

For part 2, keep connecting until all of the boxes are in one circuit. The answer is the product of the `x` values for the last connection.

### My original solution
Keep joining pairs from the sorted list until the size of the circuit is the number of boxes. This took 2 ms,
but it needed the sorted list from the parsing step.

### What Claude helped with
Claude suggested Prim's algorithm, which doesn't need the list. Start with one box and always add the closest box that is not in the circuit yet.
The longest connection that is used is the same one that would join everything together at the end.

```java
            if (step > 0 && best[next] > longest) {
                longest = best[next];
                answer = (long) points.get(next).x * points.get(from[next]).x;
            }
```

The `(long)` also fixes a possible problem in my original solution. It multiplied two `int` values, which could overflow with a different input.

Part 2 now takes about 13 ms. The total for the day went from 194 ms to 29 ms.


## Times

* Parsing: 1 ms
* Part 1 Solve time: 12 ms
* Part 2 Solve time: 11 ms

## Solutions: 

* Part 1: 102816
* Part 2: 100011612

| | |
|:---|---:|
|[Previous (Year 2025, Day 7)](../../year2025/day07/README.md)|[Next (Year 2025, Day 9)](../../year2025/day09/README.md)|
