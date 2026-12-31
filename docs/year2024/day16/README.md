# Day 16 Reindeer Maze

[Back to Top README file](../../../README.md)

## Overview

* [Puzzle Prompt](https://adventofcode.com/2024/day/16)
* Difficult Level: 6 out of 10
* [Input](https://adventofcode.com/2024/day/16/input): maze with a start (`S`), an end (`E`) and walls (`#`)
* Skills/Knowledge: Dijkstra's algorithm, Packing state into a long, Working backward

## Setup

## Parsing
Turn the lines into a grid and find the start and the end.

## General approach to both parts
A step costs 1 and a turn costs 1000, so the direction matters. The location and direction are packed into one number:
`(row * cols + col) * 4 + direction`.


## Part 1 Solution:

For part 1, find the lowest score to get from the start to the end.

### My original solution
Use Dijkstra's algorithm with a class for the state. Each state had a copy of the full path that was used to get there. This took 124 ms.

### What Claude helped with
Claude suggested keeping only the best score for each state in an array. The queue has `score * states + state`
in one `long`, so the lowest score still comes out first and no objects are needed for the states.

```java
        queue.add((long) score * scores.length + state);
```

It now runs in about 12 ms.


## Part 2 Solution:

For part 2, count the cells that are on at least one of the best paths.

### My original solution
Search again, but keep going to find all of the best paths. Every state had its own copy of the path, so this took 2122 ms.

### What Claude helped with
The scores from part 1 have everything that is needed. Claude suggested starting at the end and walking backward. The state before it is on a best path
only if its score is lower by exactly the cost of the move, which is 1 for a step and 1000 for a turn.

```java
            goBack(queue, seen, move(state, -1), scores[state] - 1);
            goBack(queue, seen, cell * 4 + (dir + 1) % 4, scores[state] - 1000);
            goBack(queue, seen, cell * 4 + (dir + 3) % 4, scores[state] - 1000);
```

A cell can be on the best paths in more than one direction, so the cells are counted instead of the states. It now runs in about 1 ms.


## Times

* Parsing: 2 ms
* Part 1 Solve time: 14 ms
* Part 2 Solve time: 1 ms

## Solutions: 

* Part 1: 98416
* Part 2: 471

| | |
|:---|---:|
|[Previous (Year 2024, Day 15)](../../year2024/day15/README.md)|[Next (Year 2024, Day 17)](../../year2024/day17/README.md)|
