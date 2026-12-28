# Day 4 Perilous Pier

[Back to Top README file](../../../README.md)

## Overview

* [Puzzle Prompt](https://adventofcode.com/2026/day/4)
* Difficult Level: 2 out of 10
* [Input](https://adventofcode.com/2026/day/4/input): lines of color letters where some are unknown (`?`)
* Skills/Knowledge: Strings, Pattern matching, Wildcards

## Setup

## General approach to both parts
Find the length of the shortest pattern that can be repeated to make the string. A `?` can be any letter.

Try each prefix, starting with a length of 1, and compare it against the rest of the string:

* If the letter in the string is `?`, it matches anything.
* If the letter in the prefix is `?`, we now know what it has to be, so fill it in.
* If the letters are different, this prefix does not work. Try the next length.

```java
                if (suffix_code.equals("?")) {
                    continue;
                }
                if (prefix_code.equals("?")) {
                    StringBuilder newPrefix = new StringBuilder(prefix);
                    newPrefix.setCharAt(prefix_index, suffix_code.charAt(0));
                    prefix = newPrefix.toString();
                    continue;
                }
```

Filling in the `?` is the important step. Without it, the same `?` could match two different letters.


## Part 1 Solution:

For part 1, find the shortest pattern for each line and add up the lengths.

```java
        return lines.stream().map(this::findRepeatingString).reduce(0L, (a, b) -> a+ b);
```


## Part 2 Solution:

For part 2, join all of the lines into one string and find the shortest pattern for that.

```java
        return findRepeatingString(lines.stream().collect(Collectors.joining()));
```


## Times

* Parsing: 1 ms
* Part 1 Solve time: 5 ms
* Part 2 Solve time: 7 ms

## Solutions: 

* Part 1: 7918
* Part 2: 1738

| | |
|:---|---:|
|[Previous (Year 2026, Day 3)](../../year2026/day03/README.md)|[Next (Year 2026, Day 5)](../../year2026/day05/README.md)|
