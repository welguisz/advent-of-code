# Day 7 Lava Flow

[Back to Top README file](../../../README.md)

## Overview

* [Puzzle Prompt](https://adventofcode.com/2026/day/7)
* Difficult Level: 5 out of 10
* [Input](https://adventofcode.com/2026/day/7/input): lines that describe where a location is, either exactly or compared to other locations
* Skills/Knowledge: Systems of equations, Gaussian elimination, Union-Find, Fractions

## Setup

## Parsing
There are three types of lines:

* `A is at 10606,13707`: an exact location
* `B is +17,-161 from A`: an offset from another location
* `D is between E and B`: the midpoint of two other locations


## Part 1 Solution:

For part 1, keep going through the list and fill in every location that can be worked out from the locations
that we already know. Stop when `SHOVEL` is known.


## Part 2 Solution:

### My original solution
For part 2, `X` cannot be found by filling in one location at a time. It comes down to a system of equations. Each line
is one equation for x and one for y:

* `A is at 5,7` becomes `A = 5`
* `B is +17,-161 from A` becomes `B - A = 17`
* `D is between E and B` becomes `2D - E - B = 0`

I could have used Z3, but decided to solve it without it. `RationalLinearSolver` does Gaussian elimination with
exact fractions, so there are no rounding problems. This took 338 ms.

### What Claude helped with
The matrix was over 1,100 rows and almost all of it was zeros. Claude suggested two changes:

* **Skip the zeros.** Each equation has at most 3 variables, but the solver was doing `BigInteger` math on every
  column. Checking `isZero()` first took part 2 down to 125 ms.
* **Group the offsets (Union-Find).** If B is a fixed offset from A, then the two move together and there is no need for
  an equation. Each location keeps its offset from the root of its group. The exact locations work the same way, as an
  offset from a made up location at 0,0.

```java
        for (LavaLocation item : values) {
            if (item.location != null) {
                join(item.name, ORIGIN, item.location);
            } else if (item.from != null) {
                join(item.name, item.from.getRight(), item.from.getLeft());
            }
        }
```

After that, only the 359 `between` lines are left for the solver. The solver finds the root of the group that has `X`,
so the offset of `X` has to be added at the end. It now runs in about 45 ms.


## Times

* Parsing: 4 ms
* Part 1 Solve time: 1 ms
* Part 2 Solve time: 44 ms

## Solutions: 

* Part 1: [10475,11012]
* Part 2: [14327,13754]

| | |
|:---|---:|
|[Previous (Year 2026, Day 6)](../../year2026/day06/README.md)|[Next (Year 2026, Day 8)](../../year2026/day08/README.md)|
