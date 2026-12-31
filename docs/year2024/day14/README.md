# Day 14 Restroom Redoubt

[Back to Top README file](../../../README.md)

## Overview

* [Puzzle Prompt](https://adventofcode.com/2024/day/14)
* Difficult Level: 6 out of 10
* [Input](https://adventofcode.com/2024/day/14/input): lines with the position and velocity of each robot, like `p=0,4 v=3,-3`
* Skills/Knowledge: Modular arithmetic, Chinese remainder theorem

## Setup

## Parsing
Use a regular expression to get the position and velocity of each robot.

## General approach to both parts
There is no need to move the robots one second at a time. The position at any time is `position + velocity * time`, and then
modulo the size of the grid. Java can return a negative remainder, so the size is added and the modulo is done again.


## Part 1 Solution:

For part 1, find where each robot is after 100 seconds. Count the robots in each quadrant and multiply the counts. Robots
in the middle row or column are not counted.


## Part 2 Solution:

For part 2, find when the robots make a picture of a Christmas tree. The puzzle doesn't say what it looks like, but in a picture
many robots are next to each other.

The X positions repeat every 101 seconds and the Y positions repeat every 103 seconds, and they don't depend on each other:

1. Check the first 101 seconds for the time when the most robots line up in one direction.
2. Check the first 103 seconds for the time when the most robots line up in the other direction.
3. Use the Chinese remainder theorem to find the time that matches both of them.

This checks 204 times instead of all 10,403.


## Times

* Parsing: 1 ms
* Part 1 Solve time: 3 ms
* Part 2 Solve time: 62 ms

## Solutions: 

* Part 1: 228410028
* Part 2: 8258

| | |
|:---|---:|
|[Previous (Year 2024, Day 13)](../../year2024/day13/README.md)|[Next (Year 2024, Day 15)](../../year2024/day15/README.md)|
