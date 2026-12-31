# Day 9 Disk Fragmenter

[Back to Top README file](../../../README.md)

## Overview

* [Puzzle Prompt](https://adventofcode.com/2024/day/9)
* Difficult Level: 5 out of 10
* [Input](https://adventofcode.com/2024/day/9/input): one long line of digits, where the digits are the lengths of a file and then free space
* Skills/Knowledge: Two pointers, Priority queue

## Setup

## Parsing
Go through the digits. The first one is a file, the next one is free space, and so on. Three things are saved:

* A map from the position on the disk to the ID of the file
* A stack with the start and length of each file
* For each length from 1 to 9, a priority queue with the start of each free space with that length

The answer to both parts is the sum of each position times the ID of the file that is there.


## Part 1 Solution:

For part 1, move one block at a time. One pointer starts on the left and looks for free space. The other one starts on the
right and looks for a block to move. Stop when they meet.


## Part 2 Solution:

For part 2, move whole files. The stack gives the files from right to left. For each file:

1. Look at the top of each priority queue for the lengths that are large enough, and use the one that is the furthest left.
2. If it is to the left of the file, move the file there.
3. If there is space left over, put it in the priority queue for its new length.

There are only 9 lengths to look at, so there is no need to search the disk for free space.


## Times

* Parsing: 13 ms
* Part 1 Solve time: 22 ms
* Part 2 Solve time: 16 ms

## Solutions: 

* Part 1: 6367087064415
* Part 2: 6390781891880

| | |
|:---|---:|
|[Previous (Year 2024, Day 8)](../../year2024/day08/README.md)|[Next (Year 2024, Day 10)](../../year2024/day10/README.md)|
