# Day 2 Fulminating Farmland

[Back to Top README file](../../../README.md)

## Overview

* [Puzzle Prompt](https://adventofcode.com/2026/day/2)
* Difficult Level: 2 out of 10
* [Input](https://adventofcode.com/2026/day/2/input): one long string made of the letters `r`, `o`, `y`, `g`, `b`, `v`
* Skills/Knowledge: Modular arithmetic, Counting, Greedy

## Setup

## Parsing
The input is a single line, so it is turned into a list of characters.

## General approach to both parts
Think of the six colors as a wheel in the order `r, o, y, g, b, v`. We start at `r` and only move forward.
Going from one color to the next costs the number of steps around the wheel, and asking for the color
that we are already on costs a full turn of 6.


## Part 1 Solution:

For part 1, follow the colors in the order given and add up the steps.

```java
        Integer diff = nextPos - currentPos;
        diff = (diff < 1) ? diff + pattern.size() : diff;
        return diff;
```


## Part 2 Solution:

For part 2, the colors can be in any order and we want the longest distance. The most expensive move is
staying on the same color (6 steps), and the next most expensive is going to the color just behind us (5 steps).

So there is no need to try different orders. Count each color, use up all of one color, and then step
backwards around the wheel: `r, v, b, g, y, o`. Every repeat costs 6 and every change of color costs 5.
If a color is missing from the input, then the step to the following color gets 1 shorter.

```java
            Long trueValue = (pos == 0) ? value : value - 1;
            distance += (value != 0) ? trueValue * 6 : 0;
```


## Times

* Parsing: 2 ms
* Part 1 Solve time: 2 ms
* Part 2 Solve time: 3 ms

## Solutions: 

* Part 1: 3686
* Part 2: 5995

| | |
|:---|---:|
|[Previous (Year 2026, Day 1)](../../year2026/day01/README.md)|[Next (Year 2026, Day 3)](../../year2026/day03/README.md)|
