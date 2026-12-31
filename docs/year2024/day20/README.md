# Day 20 Race Condition

[Back to Top README file](../../../README.md)

## Overview

* [Puzzle Prompt](https://adventofcode.com/2024/day/20)
* Difficult Level: 5 out of 10
* [Input](https://adventofcode.com/2024/day/20/input): maze with a start (`S`), an end (`E`) and walls (`#`)
* Skills/Knowledge: Grids, Manhattan distance

## Setup

## Parsing
There is only one path from `S` to `E` and it has no dead ends. Start at `E` and walk to `S`, saving the number of steps to the end for each cell.

`E` is set to 1 instead of 0. This way, a 0 is always a wall. There is also a border of 20 walls around the grid, so a cheat can never go outside of it.

## General approach to both parts
A cheat is a jump from one place on the path to another one. The time saved is the difference in the steps to the end, minus the time for the jump:

```java
                    int cheatSave = steps[state] - steps[cheatState] - manhattanDistance;
                    if (cheatSave >= 100) possibleCheats++;
```

### My original solution
Find the path with a priority queue, where each state had a copy of the path. Then compare every place on the path with every later
place, and make a list of the ones that are close enough. This took 61 ms to parse, 192 ms for part 1 and 184 ms for part 2.

### What Claude helped with
Claude's hints were that there is only one way to go from each cell, and that the locations can be stored as numbers.

From there, I came up with a different plan. With the steps to the end for each cell, only the cells around each place need to be checked,
instead of the rest of the path. Claude checked the plan and pointed out that the time for the jump also has to be subtracted.


## Part 1 Solution:

For part 1, a jump can be up to 2 steps. This went from 192 ms to about 5 ms.


## Part 2 Solution:

For part 2, a jump can be up to 20 steps, which is at most 840 cells around each place. This uses the same method as part 1 and went from 184 ms to about 35 ms.


## Times

* Parsing: 7 ms
* Part 1 Solve time: 4 ms
* Part 2 Solve time: 64 ms

## Solutions: 

* Part 1: 1485
* Part 2: 1027501

| | |
|:---|---:|
|[Previous (Year 2024, Day 19)](../../year2024/day19/README.md)|[Next (Year 2024, Day 21)](../../year2024/day21/README.md)|
