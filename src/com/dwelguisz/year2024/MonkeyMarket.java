package com.dwelguisz.year2024;

import com.dwelguisz.base.AoCDay;
import com.dwelguisz.utilities.Coord2D;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.stream.Collectors;

public class MonkeyMarket extends AoCDay {

    static final int PATTERNS = 19 * 19 * 19 * 19;

    public void solve() {
        timeMarkers[0] = Instant.now().toEpochMilli();
        List<String> lines = readResoruceFile(2024, 22, false, 0);
        List<Integer> startingSecrets = lines.stream().map(Integer::parseInt).toList();
        timeMarkers[1] = Instant.now().toEpochMilli();
        part1Answer = solutionPart1(startingSecrets);
        timeMarkers[2] = Instant.now().toEpochMilli();
        part2Answer = solutionPart2(startingSecrets);
        timeMarkers[3] = Instant.now().toEpochMilli();
    }

    int calculateOneSecret(int startingSecret) {
        int x = startingSecret;
        for (int i = 0; i < 2000; i++) {
            x = oneEvolution(x);
        }
        return x;
    }

    long solutionPart1(List<Integer> startingSecrets) {
        return startingSecrets.stream().mapToLong(this::calculateOneSecret).reduce(0L, Long::sum);
    }

    int oneEvolution(int secret) {
        int x = secret;
        x = ((x << 6) ^ x) & 0xFFFFFF;
        x = ((x >> 5) ^ x) & 0xFFFFFF;
        return ((x << 11) ^ x) & 0xFFFFFF;
    }

    long solutionPart2(List<Integer> startingSecrets) {
        int[] total = new int[PATTERNS];
        int[] lastBuyer = new int[PATTERNS];
        int buyer = 0;
        int best = 0;
        for (int secret: startingSecrets) {
            buyer++;
            int x = secret;
            int last = x % 10;
            int pattern = 0;
            for (int i = 0; i < 2000; i++) {
                x = oneEvolution(x);
                int price = x % 10;
                pattern = (pattern * 19 + price - last + 9) % PATTERNS;
                last = price;
                if (i >= 3 && lastBuyer[pattern] != buyer) {
                    lastBuyer[pattern] = buyer;
                    total[pattern] += price;
                    best = Math.max(best, total[pattern]);
                }
            }
        }
        return best;
    }
}
