# Day 10 Hoof It

[Back to Top README file](../../../README.md)

## Overview

* [Puzzle Prompt](https://adventofcode.com/2024/day/10)
* Difficult Level: 2 out of 10
* [Input](https://adventofcode.com/2024/day/10/input): grid of digits, where each digit is a height
* Skills/Knowledge: Grids, Breadth first search

## Setup

## Parsing
Turn the lines into a map of integers and find all of the places with a height of 0.

## General approach to both parts
Start from each 0 and move to neighbors that are exactly 1 higher until getting to a 9. The height always goes up,
so a path can never go back to a place where it has already been.


## Part 1 Solution:

For part 1, count how many different 9s can be reached from each 0. The end points are in a set, so each one is only counted once.


## Part 2 Solution:

For part 2, count the number of different paths. This is the same search, but the end points are in a list, so
a 9 is counted once for every path that gets there.


## Times

* Parsing: 2 ms
* Part 1 Solve time: 7 ms
* Part 2 Solve time: 5 ms

## Solutions: 

* Part 1: 496
* Part 2: 1120

| | |
|:---|---:|
|[Previous (Year 2024, Day 9)](../../year2024/day09/README.md)|[Next (Year 2024, Day 11)](../../year2024/day11/README.md)|
