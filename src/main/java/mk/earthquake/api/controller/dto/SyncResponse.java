package mk.earthquake.api.controller.dto;

import java.time.Instant;

import mk.earthquake.api.service.SyncResult;

public record SyncResponse(
        int fetchedCount,
        int storedCount,
        int filteredOutCount,
        Instant after
) {
    public static SyncResponse from(SyncResult result) {
        return new SyncResponse(
                result.fetchedCount(),
                result.storedCount(),
                result.filteredOutCount(),
                result.after()
        );
    }
}

