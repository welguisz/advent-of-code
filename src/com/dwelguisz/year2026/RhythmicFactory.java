package com.dwelguisz.year2026;

import com.dwelguisz.base.AoCDay;
import com.dwelguisz.utilities.Coord2D;
import lombok.Value;
import org.apache.commons.lang3.tuple.Pair;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class RhythmicFactory extends AoCDay {

    public static class FancyMicrowave {
        String display;
        boolean octalMode;
        List<String> buttonsPressed;

        public FancyMicrowave() {
            this.buttonsPressed = new ArrayList<>();
            this.display = "0";
            this.octalMode = false;
        }

        public FancyMicrowave(String display, boolean octalMode) {
            this.display = display;
            this.octalMode = octalMode;
        }

        public FancyMicrowave(MicrowaveState state) {
            this.display = state.getDisplay();
            this.octalMode = state.isOctalMode();
        }

        public void actionPressed(String action, List<String> values) {
            String value = values.get(0);
            if (action.equals("append")) {
                appendValue(value);
            } else if (action.equals("multiple")) {
                multiplyValue(value);
            } else if (action.equals("divide")) {
                divideValue(value);
            } else if (action.equals("replace")) {
                String newValue = values.get(1);
                replaceValues(value, newValue);
            } else if (action.equals("octal")) {
                octalModePressed();
            } else if (action.equals("backspace")) {
                backspace();
            }
        }

        public void appendValue(String value) {
            octalMode = false;
            Long newValue = Long.parseLong(value);
            if (display.equals("0")) {
                display = octalMode ? Long.toOctalString(newValue) : Long.toString(newValue);
            } else {
                Integer mode = 10;
                Long currentDisplay = Long.parseLong(this.display, mode);
                Long shiftLeft = Long.parseLong("10", mode);
                currentDisplay = currentDisplay * shiftLeft + newValue;
                String tmpStr = Long.toString(currentDisplay);
                if (tmpStr.length() <= 4) {
                    display = tmpStr;
                }
            }
        }

        public void multiplyValue(String value) {
            octalMode = false;
            Integer mode = 10;
            Long valuePressed = Long.parseLong(value);
            Long currentDisplay = Long.parseLong(this.display, mode);
            Long newValue = valuePressed * currentDisplay;
            String tmpStr = Long.toString(newValue);
            if (tmpStr.length() <= 4) {
                display = tmpStr;
            }
        }

        public void divideValue(String value) {
            octalMode = false;
            Long valuePressed = Long.parseLong(value);
            Integer mode = 10;
            Long currentDisplay = Long.parseLong(this.display, mode);
            Long newValue = currentDisplay / valuePressed;
            String tmpStr = Long.toString(newValue);
            if (tmpStr.length() <= 4) {
                display = tmpStr;
            }
        }

        public void replaceValues(String oldValue, String newValue) {
            octalMode = false;
            this.display = this.display.replaceAll(oldValue, newValue);
        }

        public void octalModePressed() {
            Integer mode = 10;
            Long currentDisplay = Long.parseLong(this.display, mode);
            octalMode ^= true;
            String tmpStr = Long.toOctalString(currentDisplay);
            if (tmpStr.length() <= 4) {
                display = tmpStr;
            }
        }

        public void backspace() {
            octalMode = false;
            if (display.length() == 1) {
                display = "0";
            }
            else {
                this.display = this.display.substring(0, this.display.length() - 1);
            }
        }

        public String getDisplay() {
            return display;
        }

        public boolean getOctalMode() {
            return octalMode;
        }
    }


    @Value
    public static class MicrowaveState {
        String display;
        boolean octalMode;
        String buttonPressed;
    }

    public void solve() {
        timeMarkers[0] = Instant.now().toEpochMilli();
        List<String> lines = readResoruceFile(2026, 5, false, 0);
        List<String> buttons = parseLines(lines);
        timeMarkers[1] = Instant.now().toEpochMilli();
        part1Answer = solutionPart1(buttons);
        timeMarkers[2] = Instant.now().toEpochMilli();
        part2Answer = solutionPart2(buttons);
        timeMarkers[3] = Instant.now().toEpochMilli();
        printExplanation = true;
        documentation();
    }

    List<String> parseLines(List<String> lines) {
        String onlyLine = lines.get(0);
        List<String> buttons = Arrays.stream(onlyLine.split(" "))
                .toList();
        return buttons;
    }

    Long solutionPart1(List<String> buttons) {
        Set<String> possibleDisplayValues = new HashSet<>();
        possibleDisplayValues.add("0");
        FancyMicrowave fancyMicrowave = new FancyMicrowave();
        for (String button : buttons) {
            FancyMicrowave level1 = new FancyMicrowave(fancyMicrowave.getDisplay(), fancyMicrowave.getOctalMode());
            Pair<String, List<String>> parsedAction = parseButton(button);
            String action = parsedAction.getLeft();
            List<String> values = parsedAction.getRight();
            level1.actionPressed(action, values);
            possibleDisplayValues.add(level1.getDisplay());
            for(String button1 : buttons) {
                FancyMicrowave level2 = new FancyMicrowave(level1.getDisplay(), level1.getOctalMode());
                Pair<String, List<String>> parsedAction2 = parseButton(button1);
                String action2 = parsedAction2.getLeft();
                List<String> values2 = parsedAction2.getRight();
                level2.actionPressed(action2, values2);
                possibleDisplayValues.add(level2.getDisplay());
                for (String button2 : buttons) {
                    FancyMicrowave level3 = new FancyMicrowave(level2.getDisplay(), level2.getOctalMode());
                    Pair<String, List<String>> parsedAction3 = parseButton(button2);
                    String action3 = parsedAction3.getLeft();
                    List<String> values3 = parsedAction3.getRight();
                    level3.actionPressed(action3, values3);
                    possibleDisplayValues.add(level3.getDisplay());
                }
            }
        }
        return possibleDisplayValues.stream()
                .map(Long::parseLong)
                .reduce(0L, (a,b) -> a+b);
    }

    Long solutionPart2(List<String> buttons) {
        Set<String> possibleDisplayValues = new HashSet<>();
        possibleDisplayValues.add("0");
        Queue<MicrowaveState> queue = new LinkedList<>();
        for (String button : buttons) {
            MicrowaveState initialState = new MicrowaveState("0", false, button);
            queue.add(initialState);
        }
        while (!queue.isEmpty()) {
            MicrowaveState state = queue.remove();
            FancyMicrowave microwave = new FancyMicrowave(state.getDisplay(), state.isOctalMode());
            Pair<String, List<String>> parsedAction = parseButton(state.getButtonPressed());
            String action = parsedAction.getLeft();
            List<String> values = parsedAction.getRight();
            microwave.actionPressed(action, values);
            if (possibleDisplayValues.contains(microwave.getDisplay())) {
                continue;
            }
            possibleDisplayValues.add(microwave.getDisplay());
            for (String button : buttons) {
                MicrowaveState newState = new MicrowaveState(microwave.getDisplay(), microwave.getOctalMode(), button);
                queue.add(newState);
            }
        }
        return possibleDisplayValues.stream()
                .map(Long::parseLong)
                .reduce(0L, (a,b) -> a+b);
    }

    private static final Pattern NUMBER_PATTERN = Pattern.compile("\\[([0-9]+)]");
    private static final Pattern MUILTIPLY_PATTERN = Pattern.compile("\\[\\*([0-9]+)]");
    private static final Pattern DIVIDE_PATTERN = Pattern.compile("\\[/([0-9]+)]");
    private static final Pattern REPLACE_PATTERN = Pattern.compile("\\[([0-9]+)->([0-9]+)]");

    Pair<String, List<String>> parseButton(String button) {

        if (button.equals("[bksp]")) {
            List<String> values = new ArrayList<>();
            values.add("0");
            return Pair.of("backspace", values);
        } else if (button.equals("[oct]")) {
            List<String> values = new ArrayList<>();
            values.add("0");
            return Pair.of("octal", values);
        } else {
            Matcher numberMatcher = NUMBER_PATTERN.matcher(button);
            Matcher multiplyMatcher = MUILTIPLY_PATTERN.matcher(button);
            Matcher divideMatcher = DIVIDE_PATTERN.matcher(button);
            Matcher replaceMatcher = REPLACE_PATTERN.matcher(button);
            if (numberMatcher.matches()) {
                List<String> values = new ArrayList<>();
                values.add(numberMatcher.group(1));
                return Pair.of("append", values);
            } else if (multiplyMatcher.matches()) {
                List<String> values = new ArrayList<>();
                values.add(multiplyMatcher.group(1));
                return Pair.of("multiple", values);
            } else if (divideMatcher.matches()) {
                List<String> values = new ArrayList<>();
                values.add(divideMatcher.group(1));
                return Pair.of("divide", values);
            } else if (replaceMatcher.matches()) {
                List<String> values = new ArrayList<>();
                values.add(replaceMatcher.group(1));
                values.add(replaceMatcher.group(2));
                return Pair.of("replace", values);
            }
        }
        return null;
    }

    void documentation() {
        puzzleName = "Rhythmic Factory";
        difficultLevel = "3 out of 10";
        inputDescription = "one line of microwave buttons, like `[oct] [*5] [bksp] [1->9] [6]`";
        skills = List.of("Regex", "Simulation", "Breadth First Search");
        setup = """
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
""";
        part1Solution = """
For part 1, press up to three buttons and add up all of the different values that can be displayed. With only
three presses, three nested loops over the buttons are enough. Every value goes in a Set.
""";
        part2Solution = """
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
""";
    }
}
