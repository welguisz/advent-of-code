# Day 2 Gift Shop

[Back to Top README file](../../../README.md)

## Overview

* [Puzzle Prompt](https://adventofcode.com/2025/day/2)
* Difficult Level: 2 out of 10
* [Input](https://adventofcode.com/2025/day/2/input): one line of comma-separated ranges of product IDs
* Skills/Knowledge: Number patterns, Integer division, Sets

## Setup

## Parsing
Split the line on `,` and then split each range on `-`. Each range becomes a pair of longs.

## General approach to both parts
An ID is invalid if it is a block of digits that repeats. The answer is the sum of all of the invalid IDs in the ranges.


## Part 1 Solution:

For part 1, an ID is invalid if a block of digits is repeated exactly twice, like `4747`.

### My original solution
Go through every number in every range, turn it into a string and check if the first half is equal to the second half.
The ranges have about 1.9 million numbers, so this took 85 ms.

### What Claude helped with
Claude suggested building the invalid IDs instead of searching for them. A repeating number is a block times a multiplier:

* `4747 = 47 * 101`
* `474747 = 47 * 10101`

Dividing the ends of the range by the multiplier tells us which blocks are inside the range. The low end has to be rounded up.

```java
            long first = Math.max(smallest, (low + multiplier - 1) / multiplier);
            long last = Math.min(size -1, high / multiplier);
            for (long block = first; block <= last; block++) {
                found.add(block * multiplier);
            }
```

It now runs in less than 1 ms.


## Part 2 Solution:

For part 2, the block can be repeated two or more times.

### My original solution
For every number, try each block size that divides the length evenly, repeat the block and compare it with the number. This took 212 ms.

### What Claude helped with
Use the same `addRepeats` method as part 1, but call it for 2 repeats, 3 repeats, and so on up to the number of digits.

Some numbers can be built in more than one way. `222222` is `2` six times, `22` three times and `222` two times.
Keeping the numbers in a set makes sure that each one is only counted once.

It now runs in about 1 ms.


## Times

* Parsing: 1 ms
* Part 1 Solve time: 0 ms
* Part 2 Solve time: 0 ms

## Solutions: 

* Part 1: 12599655151
* Part 2: 20942028255

| | |
|:---|---:|
|[Previous (Year 2025, Day 1)](../../year2025/day01/README.md)|[Next (Year 2025, Day 3)](../../year2025/day03/README.md)|
