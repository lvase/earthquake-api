package mk.earthquake.api.controller.dto;

import java.time.Instant;

import mk.earthquake.api.domain.EarthquakeEvent;

public record EarthquakeResponse(
        Long id,
        String usgsEventId,
        Double magnitude,
        String magType,
        String place,
        String title,
        Instant eventTime,
        Double latitude,
        Double longitude,
        Double depth
) {
    public static EarthquakeResponse from(EarthquakeEvent event) {
        return new EarthquakeResponse(
                event.getId(),
                event.getUsgsEventId(),
                event.getMagnitude(),
                event.getMagType(),
                event.getPlace(),
                event.getTitle(),
                event.getEventTime(),
                event.getLatitude(),
                event.getLongitude(),
                event.getDepth()
        );
    }
}

