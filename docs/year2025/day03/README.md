# Day 3 Lobby

[Back to Top README file](../../../README.md)

## Overview

* [Puzzle Prompt](https://adventofcode.com/2025/day/3)
* Difficult Level: 2 out of 10
* [Input](https://adventofcode.com/2025/day/3/input): lines of digits, where each line is a bank of batteries
* Skills/Knowledge: Greedy algorithm

## Setup

## Parsing
No parsing is needed. Each line is a bank and each digit is the joltage of one battery.

## General approach to both parts
We need to turn on a fixed number of batteries in each bank to make the largest number. The batteries have to stay in order.
Both parts use the same method with a different number of batteries.

A number is larger when its first digit is larger, so we can be greedy. For each digit:

1. Find the largest digit that still leaves enough batteries for the rest of the number.
2. If there is a tie, use the first one, since that leaves the most choices for later.
3. Start the next search right after that position.

```java
        for (int i = size-1; i >= 0; i--) {
            value *= 10;
            int maxValue = values.subList(position, values.size() - i).stream().mapToInt(Integer::intValue).max().getAsInt();
            value += maxValue;
            position = values.subList(position, values.size() - i).indexOf(maxValue) + position + 1;
        }
```


## Part 1 Solution:

For part 1, call the method with 2 batteries and add up the values for all of the banks.


## Part 2 Solution:

For part 2, call the same method with 12 batteries. The number has 12 digits, so the value has to be a `long`.


## Times

* Parsing: 1 ms
* Part 1 Solve time: 18 ms
* Part 2 Solve time: 3 ms

## Solutions: 

* Part 1: 17694
* Part 2: 175659236361660

| | |
|:---|---:|
|[Previous (Year 2025, Day 2)](../../year2025/day02/README.md)|[Next (Year 2025, Day 4)](../../year2025/day04/README.md)|
