# Day 12 Christmas Tree Farm

[Back to Top README file](../../../README.md)

## Overview

* [Puzzle Prompt](https://adventofcode.com/2025/day/12)
* Difficult Level: 3 out of 10
* [Input](https://adventofcode.com/2025/day/12/input): shapes of the presents, and then regions with a size and how many of each present have to fit
* Skills/Knowledge: Area calculation, Looking at the input

## Setup

## Parsing
The sections are separated by blank lines. For each shape, we only need the number of `#`. The last section has the regions, where
each line is `[WIDTH]x[LENGTH]: [QUANTITIES]`.


## Part 1 Solution:

We need to count the regions that can fit all of their presents. In general, this is a hard packing problem, but two quick
checks are enough for my input:

1. If the presents have more `#` than the region has spaces, they can't fit.
2. Every present fits in a 3x3 square. If the region has enough 3x3 squares for all of the presents, they fit without any packing.

```java
                int most_presents = Math.floorDiv(pair.getLeft().x,  3) * Math.floorDiv(pair.getLeft().y, 3);
                int total_presents = pair.getRight().stream().reduce(0, Integer::sum);
                results += (total_presents <= most_presents) ? 1 : 0;
```

Every region in my input is decided by one of these checks. This won't work for every input. A region
that is between the two checks is counted as not fitting, but it might fit if the presents are packed together.


## Part 2 Solution:

There is no puzzle to solve for part 2. It is the last day of the year, so the code just returns 0.


## Times

* Parsing: 3 ms
* Part 1 Solve time: 1 ms
* Part 2 Solve time: 0 ms

## Solutions: 

* Part 1: 433
* Part 2: 0

| | |
|:---|---:|
|[Previous (Year 2025, Day 11)](../../year2025/day11/README.md)|[Next (Year 2025, Day 13)](../../year2025/day13/README.md)|
