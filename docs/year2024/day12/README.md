# Day 12 Garden Groups

[Back to Top README file](../../../README.md)

## Overview

* [Puzzle Prompt](https://adventofcode.com/2024/day/12)
* Difficult Level: 4 out of 10
* [Input](https://adventofcode.com/2024/day/12/input): grid of letters, where each letter is a type of plant
* Skills/Knowledge: Flood fill, Grids, Sets

## Setup

## Parsing
Group the plots by letter. The same letter can be in more than one region.

## General approach to both parts
Use a flood fill to find each region. The area is the number of plots.


## Part 1 Solution:

For part 1, the price is the area times the perimeter. For each plot, every neighbor that is not in the region adds 1 to the perimeter.

### My original solution
The plots for each letter were in a list, and the flood fill checked if a neighbor was in that list. This took 53 ms.

### What Claude helped with
Looking for something in a list goes through it one at a time. Claude's hint was to look at the type of `group`. I changed it to a set,
starting from the parsing. It now takes about 20 ms.


## Part 2 Solution:

For part 2, the price is the area times the number of sides.

While finding the perimeter, save each plot and the direction of the edge. For each direction, plots that are next to each other
are part of the same side. So the number of sides is the number of groups, which is another flood fill.

### What Claude helped with
The change to a set also helped part 2, which went from 39 ms to about 11 ms.


## Times

* Parsing: 4 ms
* Part 1 Solve time: 23 ms
* Part 2 Solve time: 11 ms

## Solutions: 

* Part 1: 1546338
* Part 2: 978590

| | |
|:---|---:|
|[Previous (Year 2024, Day 11)](../../year2024/day11/README.md)|[Next (Year 2024, Day 13)](../../year2024/day13/README.md)|
