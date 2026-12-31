# Day 4 Ceres Search

[Back to Top README file](../../../README.md)

## Overview

* [Puzzle Prompt](https://adventofcode.com/2024/day/4)
* Difficult Level: 2 out of 10
* [Input](https://adventofcode.com/2024/day/4/input): grid of letters
* Skills/Knowledge: Grids, Searching

## Setup

## Parsing
Turn the lines into a grid of characters.

## General approach to both parts
Find a letter to start from and make a small grid around it. Anything outside of the big grid is filled with a `Q`, so there
is no need to check the edges.


## Part 1 Solution:

For part 1, find `XMAS` in all 8 directions. For each `X`, read 4 letters in every direction and count the ones that spell the word.


## Part 2 Solution:

For part 2, find two `MAS` in the shape of an X. Every one of these has an `A` in the middle, so start from each `A` and look at the
corners. Both diagonals have to be `MS` or `SM`.


## Times

* Parsing: 2 ms
* Part 1 Solve time: 16 ms
* Part 2 Solve time: 5 ms

## Solutions: 

* Part 1: 2532
* Part 2: 1941

| | |
|:---|---:|
|[Previous (Year 2024, Day 3)](../../year2024/day03/README.md)|[Next (Year 2024, Day 5)](../../year2024/day05/README.md)|
