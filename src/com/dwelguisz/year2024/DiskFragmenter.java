package com.dwelguisz.year2024;

import com.dwelguisz.base.AoCDay;
import org.apache.commons.lang3.tuple.Pair;

import java.time.Instant;
import java.util.*;
import java.util.stream.LongStream;

public class DiskFragmenter extends AoCDay {
    Map<Long, Long> diskG;
    Stack<Pair<Long, Long>> filesG;
    List<PriorityQueue<Long>> freeSpace;
    Long fileId;

    public void solve() {
        timeMarkers[0] = Instant.now().toEpochMilli();
        List<String> lines = readResoruceFile(2024, 9, false, 0);
        String[] diskmap = lines.get(0).split("");
        createPartitions(diskmap);
        timeMarkers[1] = Instant.now().toEpochMilli();
        part1Answer = solutionPart1(new HashMap<>(diskG));
        timeMarkers[2] = Instant.now().toEpochMilli();
        part2Answer = solutionPart2(diskG, filesG, freeSpace);
        timeMarkers[3] = Instant.now().toEpochMilli();
        printExplanation = true;
        documentation();
    }

    void createPartitions(String[] diskmap) {
        diskG = new HashMap<>();
        filesG = new Stack<>();
        freeSpace = new ArrayList<>();
        for (long i = 0; i < 10; i++) {
            freeSpace.add(new PriorityQueue<>(500, (b,a) -> Math.toIntExact(b - a)));
        }
        Long diskLoc = 0L;
        fileId = 0L;
        boolean usedSpace = true;
        for (String digit : diskmap) {
            long length = Long.parseLong(digit);
            if (usedSpace) {
                filesG.push(Pair.of(diskLoc, length));
                for (int i = 0; i < length; i++) {
                    diskG.put(diskLoc + i, fileId);
                }
                fileId++;
            } else {
                if (length > 0L) {
                    PriorityQueue<Long> tmp = freeSpace.get(Math.toIntExact(length));
                    tmp.add(diskLoc);
                }
            }
            usedSpace ^= true;
            diskLoc += length;
        }
    }

    long solutionPart1(Map<Long, Long> disk) {
        long left = 0;
        long right = disk.keySet().stream().max(Long::compare).get();
        while (left < right) {
            if (disk.containsKey(right)) {
                Long copyFileId = disk.get(right);
                disk.remove(right);
                while (disk.containsKey(left)) {
                    left++;
                }
                disk.put(left, copyFileId);
            }
            right--;
        }
        return disk.entrySet().stream()
                .map(e -> e.getKey() * e.getValue())
                .reduce(0L, Long::sum);
    }

    long solutionPart2(Map<Long, Long> disk, Stack<Pair<Long, Long>> files, List<PriorityQueue<Long>> freeSpace) {
        while (!files.isEmpty()) {
            Pair<Long, Long> fileInfo = files.pop();
            Long fileSize = fileInfo.getRight();
            int sizeToUse = -1;
            long smallestLoc = Long.MAX_VALUE;
            for (int i = Math.toIntExact(fileSize); i < 10; i++) {
                PriorityQueue<Long> tmp = freeSpace.get(i);
                if (!tmp.isEmpty()) {
                    Long nextLoc = tmp.peek();
                    if (nextLoc < smallestLoc) {
                        smallestLoc = nextLoc;
                        sizeToUse = i;
                    }
                }
            }
            if (sizeToUse > -1) {
                PriorityQueue<Long> tmp = freeSpace.get(sizeToUse);
                final long insertPosition = tmp.peek();
                final long fileLoc = fileInfo.getLeft();
                int remainingSpace = sizeToUse - Math.toIntExact(fileSize);
                if (fileLoc < insertPosition) {
                    continue;
                }
                tmp.poll();
                if (remainingSpace > 0) {
                    PriorityQueue<Long> tmp2 = freeSpace.get(remainingSpace);
                    tmp2.add(insertPosition + fileSize);
                }
                LongStream.range(0, fileInfo.getRight()).forEach(i -> {
                    disk.remove(fileLoc + i);
                    disk.put(insertPosition + i, (long) files.size());
                });
            }
        }
        return disk.entrySet().stream()
                .map(e -> e.getKey() * e.getValue())
                .reduce(0L, Long::sum);
    }

    void documentation() {
        puzzleName = "Disk Fragmenter";
        difficultLevel = "5 out of 10";
        inputDescription = "one long line of digits, where the digits are the lengths of a file and then free space";
        skills = List.of("Two pointers", "Priority queue");
        setup = """
## Parsing
Go through the digits. The first one is a file, the next one is free space, and so on. Three things are saved:

* A map from the position on the disk to the ID of the file
* A stack with the start and length of each file
* For each length from 1 to 9, a priority queue with the start of each free space with that length

The answer to both parts is the sum of each position times the ID of the file that is there.
""";
        part1Solution = """
For part 1, move one block at a time. One pointer starts on the left and looks for free space. The other one starts on the
right and looks for a block to move. Stop when they meet.
""";
        part2Solution = """
For part 2, move whole files. The stack gives the files from right to left. For each file:

1. Look at the top of each priority queue for the lengths that are large enough, and use the one that is the furthest left.
2. If it is to the left of the file, move the file there.
3. If there is space left over, put it in the priority queue for its new length.

There are only 9 lengths to look at, so there is no need to search the disk for free space.
""";
    }
}
