# Day 22 Monkey Market

[Back to Top README file](../../../README.md)

## Overview

* [Puzzle Prompt](https://adventofcode.com/2024/day/22)
* Difficult Level: 5 out of 10
* [Input](https://adventofcode.com/2024/day/22/input): lines with the starting secret number for each buyer
* Skills/Knowledge: Bit manipulation, Base 19 numbers, Arrays

## Setup

## Parsing
Each line is an integer.

## General approach to both parts
Multiplying by 64, dividing by 32 and multiplying by 2048 are all shifts. The modulo is a power of 2, so it can be done with an `&`.

```java
        x = ((x << 6) ^ x) & 0xFFFFFF;
        x = ((x >> 5) ^ x) & 0xFFFFFF;
        return ((x << 11) ^ x) & 0xFFFFFF;
```


## Part 1 Solution:

For part 1, calculate the 2000th secret number for each buyer and add them up.


## Part 2 Solution:

For part 2, find the four price changes that get the most bananas. The monkey sells the first time that it sees the four changes for each buyer.

### My original solution
Keep the last four changes in a queue and turn them into a list. The list was the key for a map with the total and for a set with
the lists that this buyer already had. This made a new list for each of the 4 million prices and took 1252 ms.

### What Claude helped with
Each change is from -9 to 9, which is 19 values. Claude suggested adding 9 to each one and using the four changes as a 4 digit number in base 19.
There are only 130,321 of these, so arrays can be used instead of the map and the set.

```java
                pattern = (pattern * 19 + price - last + 9) % PATTERNS;
```

The modulo removes the oldest change. To know if a buyer already had a pattern, `lastBuyer` stores the last buyer that had it, so nothing has to be
cleared for the next buyer.

It now runs in about 35 ms.


## Times

* Parsing: 1 ms
* Part 1 Solve time: 12 ms
* Part 2 Solve time: 33 ms

## Solutions: 

* Part 1: 16619522798
* Part 2: 1854

| | |
|:---|---:|
|[Previous (Year 2024, Day 21)](../../year2024/day21/README.md)|[Next (Year 2024, Day 23)](../../year2024/day23/README.md)|
