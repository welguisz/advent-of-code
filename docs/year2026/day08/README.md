# Day 8 Word Pass

[Back to Top README file](../../../README.md)

## Overview

* [Puzzle Prompt](https://adventofcode.com/2026/day/8)
* Difficult Level: 4 out of 10
* [Input](https://adventofcode.com/2026/day/8/input): a seed, the start of the password and the length of the password
* Skills/Knowledge: Strings, Triangular numbers, Working backwards

## Setup

## Parsing
There are three lines, and the value that we need is after the `: ` on each one.

## How the string grows
Start with the seed. On step 1, add 1 character to the end. On step 2, add 2 characters, and so on. The characters added on
step `n` are the `n` characters starting at position `n`, reversed.


## Part 1 Solution:

For part 1, build the string until it is long enough and then take the password out of it.

```java
        while(currentSeed.length() < neededLength) {
            String tmp = new StringBuilder(currentSeed.substring(currentStep-1, currentStep*2-1)).reverse().toString();
            currentSeed.append(tmp);
            currentStep++;
        }
```


## Part 2 Solution:

For part 2, the password starts 100,000,000,000,000 characters later, so the string cannot be built. Instead, work backwards. Every
character was copied from an earlier position. Keep going back until the position is inside of the seed.

After `n` steps, `1 + 2 + ... + n` characters have been added, which is a triangular number. To find the step that added a
character, find the first triangular number that covers its position. From there, we know how far into that step it is,
and undoing the reverse gives the position it was copied from.

```java
        long triangular_base = target - length;
        long covering_triangle = triangleReverse(triangular_base);
        long previous_triangle = (covering_triangle * (covering_triangle-1))/2;
        long reverse = covering_triangle - (triangular_base -  previous_triangle);
        return reverse + covering_triangle;
```

A nice thing about this puzzle is that part 1 can be used as a test case for part 2.


## Times

* Parsing: 1 ms
* Part 1 Solve time: 0 ms
* Part 2 Solve time: 0 ms

## Solutions: 

* Part 1: jbcdhvdfvbcdfnjb
* Part 2: fdhvnjbbvfnjbcdh

| | |
|:---|---:|
|[Previous (Year 2026, Day 7)](../../year2026/day07/README.md)|[Next (Year 2026, Day 9)](../../year2026/day09/README.md)|
