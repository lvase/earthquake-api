package mk.earthquake.api.service;

import java.time.Instant;

public record SyncResult(
        int fetchedCount,
        int storedCount,
        int filteredOutCount,
        Instant after
) {
}

