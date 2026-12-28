# Day 10 Icy Expanse

[Back to Top README file](../../../README.md)

## Overview

* [Puzzle Prompt](https://adventofcode.com/2026/day/10)
* Difficult Level: 6 out of 10
* [Input](https://adventofcode.com/2026/day/10/input): mazes with robots (`@`), shelters (`S`) and walls (`#`), separated by blank lines
* Skills/Knowledge: Breadth First Search, A*, Heuristics, Mixed radix numbers

## Setup

## Parsing
The input has several regions. In each region, there are columns that are walls from top to bottom, so a region can be
split into smaller mazes that each have one robot and one shelter.

## General approach to both parts
Find the number of steps for each region and multiply them together.


## Part 1 Solution:

For part 1, the robots are independent. Find the shortest path for each robot and add them together to get
the number for the region.


## Part 2 Solution:

For part 2, every robot gets the same moves, and they all have to be in their shelters at the same time. If a robot
would hit a wall, it stays where it is.

### My original solution
I used A* where the state is the location of every robot. To guess how far there is to go, I did a reverse BFS from each
shelter to get the distance from every cell. The robot that is the furthest away gives the least number of steps that are left.

This took 750 ms and looked at about 230,000 states.

### What Claude helped with
The reverse BFS was the right idea, but the guess was too low. It treats each robot as if it can move on its own, and the hard part is
that moving one robot home can push another one away. Claude suggested two changes:

* **Make each state cheap.** Number the open cells and work out ahead of time where each move goes. All of the locations are then
  packed into one `long`. It works like a number where each robot is a digit, and the base is the number of cells in its
  maze. This took part 2 down to 231 ms.

```java
                key = key * smallRegion.cellCount + position[i];
```

* **Do the reverse BFS on pairs of robots.** For every pair, find the least number of shared moves that gets both of them home. The
  largest value over all of the pairs is a much better guess and is still never too high. Only about 3,100 states are needed now.

There were two things to watch out for:

* Use the maximum and not the sum. One move can help several robots, so a sum can be too high, and then A* can
  return a path that is not the shortest.
* A robot that hits a wall stays where it is, so the reverse BFS has to be built from the forward moves.

It now runs in about 90 ms.


## Times

* Parsing: 8 ms
* Part 1 Solve time: 4 ms
* Part 2 Solve time: 86 ms

## Solutions: 

* Part 1: 43687987200
* Part 2: 916164000

| | |
|:---|---:|
|[Previous (Year 2026, Day 9)](../../year2026/day09/README.md)|[Next (Year 2026, Day 11)](../../year2026/day11/README.md)|
