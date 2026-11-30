package com.didimdol.domain.report.service;

import java.util.Arrays;
import java.util.Comparator;
import java.util.stream.IntStream;

final class Percentages {

    private Percentages() {
    }

    static int[] of(long... values) {
        int[] result = new int[values.length];
        long total = Arrays.stream(values).sum();
        if (total == 0) {
            return result;
        }
        for (int i = 0; i < values.length; i++) {
            result[i] = (int) (values[i] * 100 / total);
        }
        int rest = 100 - Arrays.stream(result).sum();
        IntStream.range(0, values.length)
                .boxed()
                .sorted(Comparator.comparingLong((Integer i) -> values[i] * 100 % total).reversed())
                .limit(rest)
                .forEach(i -> result[i]++);
        return result;
    }
}
