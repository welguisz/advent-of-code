# Day 5 Rhythmic Factory

[Back to Top README file](../../../README.md)

## Overview

* [Puzzle Prompt](https://adventofcode.com/2026/day/5)
* Difficult Level: 3 out of 10
* [Input](https://adventofcode.com/2026/day/5/input): one line of microwave buttons, like `[oct] [*5] [bksp] [1->9] [6]`
* Skills/Knowledge: Regex, Simulation, Breadth First Search

## Setup

## Parsing
Split the line on spaces and use a regex to work out what each button does:

* `[6]`: add the digit to the end of the display
* `[*5]`: multiply
* `[/3]`: divide
* `[1->9]`: replace every 1 with a 9
* `[bksp]`: remove the last digit
* `[oct]`: change the display to octal

## General approach to both parts
The `FancyMicrowave` class holds the display and has a method for each button. If multiplying, adding a digit
or changing to octal would make the display longer than 4 digits, then the display does not change.


## Part 1 Solution:

For part 1, press up to three buttons and add up all of the different values that can be displayed. With only
three presses, three nested loops over the buttons are enough. Every value goes in a Set.


## Part 2 Solution:

For part 2, there is no limit on the number of presses. This is a BFS that starts with a display of 0. If a
display has been seen before, stop there. Since the display can only have 4 digits, the search has to end.

```java
            if (possibleDisplayValues.contains(microwave.getDisplay())) {
                continue;
            }
            possibleDisplayValues.add(microwave.getDisplay());
            for (String button : buttons) {
                MicrowaveState newState = new MicrowaveState(microwave.getDisplay(), microwave.getOctalMode(), button);
                queue.add(newState);
            }
```


## Times

* Parsing: 1 ms
* Part 1 Solve time: 4 ms
* Part 2 Solve time: 63 ms

## Solutions: 

* Part 1: 16122
* Part 2: 41730060

| | |
|:---|---:|
|[Previous (Year 2026, Day 4)](../../year2026/day04/README.md)|[Next (Year 2026, Day 6)](../../year2026/day06/README.md)|
