# Day 11 Reactor

[Back to Top README file](../../../README.md)

## Overview

* [Puzzle Prompt](https://adventofcode.com/2025/day/11)
* Difficult Level: 4 out of 10
* [Input](https://adventofcode.com/2025/day/11/input): lines with a device and the devices that it is connected to
* Skills/Knowledge: Graphs, Depth first search, Memoization

## Setup

## Parsing
Each line is `device: output output ...`. This is turned into a map from the device to the list of its outputs.

## General approach to both parts
Count the paths from a starting device to `out`. Both parts use the same depth first search with memoization. The number of paths
from a device is the sum of the paths from each of its outputs.


## Part 1 Solution:

For part 1, count the paths from `you` to `out`. There are no devices that have to be visited.

I first solved this with a breadth first search that kept every path. That method is still in the code as `solutionPart1BFS`.


## Part 2 Solution:

For part 2, count the paths from `svr` to `out` that go through both `fft` and `dac`. There are over 401 trillion paths, so
memoization is needed.

The key for the cache is the device and which of the required devices have been visited. Only `fft` and `dac` are
kept in the visited set. If every device was kept, almost every key would be different and the cache wouldn't help.

```java
                if (mustIncludeNodes.contains(neighbor)) {
                    newVisitedNode.add(neighbor);
                }
```

When we get to `out`, the path only counts if both of the required devices were visited.


## Times

* Parsing: 3 ms
* Part 1 Solve time: 0 ms
* Part 2 Solve time: 5 ms

## Solutions: 

* Part 1: 782
* Part 2: 401398751986160

| | |
|:---|---:|
|[Previous (Year 2025, Day 10)](../../year2025/day10/README.md)|[Next (Year 2025, Day 12)](../../year2025/day12/README.md)|
