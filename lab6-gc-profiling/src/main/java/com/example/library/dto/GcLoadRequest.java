package com.example.library.dto;

/**
 * Параметри навантаження для GC-дослідження.
 */
public record GcLoadRequest(
        int cycles,
        int objectsPerCycle,
        int payloadSizeKb,
        boolean persistToDatabase,
        boolean requestGcAfterCycle
) {
    public GcLoadRequest normalized() {
        int safeCycles = Math.max(1, Math.min(cycles, 100));
        int safeObjects = Math.max(1, Math.min(objectsPerCycle, 100_000));
        int safePayload = Math.max(1, Math.min(payloadSizeKb, 1024));

        return new GcLoadRequest(
                safeCycles,
                safeObjects,
                safePayload,
                persistToDatabase,
                requestGcAfterCycle
        );
    }
}
