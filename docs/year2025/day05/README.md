# Day 5 Cafeteria

[Back to Top README file](../../../README.md)

## Overview

* [Puzzle Prompt](https://adventofcode.com/2025/day/5)
* Difficult Level: 2 out of 10
* [Input](https://adventofcode.com/2025/day/5/input): ranges of fresh ingredient IDs, a blank line, and then a list of ingredient IDs
* Skills/Knowledge: Merging intervals, Sorting, Stack

## Setup

## Parsing
The lines before the blank line are ranges and become pairs of longs. The lines after it are the ingredient IDs.

## General approach to both parts
An ingredient is fresh if its ID is in at least one of the ranges. Both ends of a range are included and ranges can overlap.


## Part 1 Solution:

For part 1, count the ingredients that are in at least one range. For each ingredient, go through the ranges and stop at the
first one that contains it.


## Part 2 Solution:

For part 2, count all of the IDs that are fresh. The ranges are too large to list every ID and they overlap, so
the ranges need to be merged first.

1. Sort the ranges by where they start.
2. Compare the next range with the last merged range, which is on the top of the stack.
3. If the next range starts before the last one ends, combine them. If not, push it as a new range.

```java
            if (a <= y) {
                finalIngredients.push(Pair.of(x, Long.max(b, y)));
            } else {
                finalIngredients.push(pair);
                finalIngredients.push(next);
            }
```

The `Long.max` is needed because one range can be completely inside of another one. The answer is the sum of
`end - start + 1` for the merged ranges.


## Times

* Parsing: 2 ms
* Part 1 Solve time: 4 ms
* Part 2 Solve time: 1 ms

## Solutions: 

* Part 1: 638
* Part 2: 352946349407338

| | |
|:---|---:|
|[Previous (Year 2025, Day 4)](../../year2025/day04/README.md)|[Next (Year 2025, Day 6)](../../year2025/day06/README.md)|
