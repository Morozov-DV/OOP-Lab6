package com.example.library.dto;

import java.util.List;

/**
 * Результат виконання GC-навантаження.
 */
public record GcLoadResult(
        long startedAtEpochMs,
        long finishedAtEpochMs,
        long durationMs,
        long createdObjects,
        long databaseRows,
        long usedMemoryBeforeBytes,
        long usedMemoryAfterBytes,
        long maxMemoryBytes,
        List<CycleResult> cycles
) {
    public record CycleResult(
            int cycle,
            long durationMs,
            long usedBeforeBytes,
            long usedAfterAllocationBytes,
            long usedAfterReleaseBytes
    ) {
    }
}
