# Day 5 Print Queue

[Back to Top README file](../../../README.md)

## Overview

* [Puzzle Prompt](https://adventofcode.com/2024/day/5)
* Difficult Level: 4 out of 10
* [Input](https://adventofcode.com/2024/day/5/input): rules like `47|53`, a blank line, and then lists of page numbers
* Skills/Knowledge: Sorting, Sets

## Setup

## Parsing
The rules are above the blank line and the manuals are below it.

## General approach to both parts
A rule `47|53` means that page 47 has to be before page 53, but only if both pages are in the manual.


## Part 1 Solution:

For part 1, add up the middle page of each manual that is already in the correct order.

### My original solution
For each manual, go through all of the rules. If both pages are in the manual, compare their positions. This took 47 ms.

### What Claude helped with
The code made a new set of the pages for every rule. There are 1,176 rules, so the same set was made over and over for each manual.
Claude's hint was to look at how many times this happens.

I moved the set outside of the loop, so it is made once for each manual. It now takes about 15 ms.


## Part 2 Solution:

For part 2, fix the manuals that are not in order and add up their middle pages.

### My original solution
Keep the position of each page in a map. Go through the rules and swap the two pages when a rule is broken.
Do this again until all of the rules are followed. This took 46 ms.

### What Claude helped with
The change in part 1 also helped here, since every manual is checked first. It now takes about 30 ms. Most of
the time is now spent on fixing the manuals.


## Times

* Parsing: 3 ms
* Part 1 Solve time: 15 ms
* Part 2 Solve time: 23 ms

## Solutions: 

* Part 1: 5991
* Part 2: 5479

| | |
|:---|---:|
|[Previous (Year 2024, Day 4)](../../year2024/day04/README.md)|[Next (Year 2024, Day 6)](../../year2024/day06/README.md)|
