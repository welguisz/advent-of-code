# Day 8 Resonant Collinearity

[Back to Top README file](../../../README.md)

## Overview

* [Puzzle Prompt](https://adventofcode.com/2024/day/8)
* Difficult Level: 3 out of 10
* [Input](https://adventofcode.com/2024/day/8/input): grid with antennas, where each letter or digit is a frequency
* Skills/Knowledge: Grids, Vectors, Sets

## Setup

## Parsing
Put the locations of the antennas in a map, using the frequency as the key.

## General approach to both parts
For every pair of antennas with the same frequency, find the difference between them. Adding the difference to the first antenna gives
an antinode. Every pair is used in both orders, so both sides are covered. The antinodes are in a set, so each location is only counted once.


## Part 1 Solution:

For part 1, each pair has one antinode on each side, if it is inside of the grid.


## Part 2 Solution:

For part 2, keep adding the difference until it goes outside of the grid. The antennas are also antinodes.


## Times

* Parsing: 1 ms
* Part 1 Solve time: 5 ms
* Part 2 Solve time: 2 ms

## Solutions: 

* Part 1: 240
* Part 2: 955

| | |
|:---|---:|
|[Previous (Year 2024, Day 7)](../../year2024/day07/README.md)|[Next (Year 2024, Day 9)](../../year2024/day09/README.md)|
