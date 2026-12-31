# Day 23 LAN Party

[Back to Top README file](../../../README.md)

## Overview

* [Puzzle Prompt](https://adventofcode.com/2024/day/23)
* Difficult Level: 5 out of 10
* [Input](https://adventofcode.com/2024/day/23/input): lines with two computers that are connected, like `kh-tc`
* Skills/Knowledge: Graphs, Cliques, Sets

## Setup

## Parsing
For each connection, add each computer to the other one's list. After that, any computer that is connected to both of them makes a group of three. These groups are
saved while parsing.


## Part 1 Solution:

For part 1, count the groups of three where at least one computer starts with `t`.


## Part 2 Solution:

For part 2, find the largest group where every computer is connected to all of the others. This is called a clique.

1. Start with one of the groups of three from the parsing.
2. Find a computer that is connected to everyone in the group and add it.
3. Keep going until no more computers can be added.

Computers that are already in a group are not used to start a new one. This always takes the first computer that fits and never goes back, so
it might not find the largest group for every input, but it works for mine.

The answer is the names of the computers in order, joined with commas.


## Times

* Parsing: 9 ms
* Part 1 Solve time: 4 ms
* Part 2 Solve time: 3 ms

## Solutions: 

* Part 1: 1437
* Part 2: da,do,gx,ly,mb,ns,nt,pz,sc,si,tp,ul,vl

| | |
|:---|---:|
|[Previous (Year 2024, Day 22)](../../year2024/day22/README.md)|[Next (Year 2024, Day 24)](../../year2024/day24/README.md)|
