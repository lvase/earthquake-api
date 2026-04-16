package mk.earthquake.api.service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import mk.earthquake.api.client.UsgsEarthquakeClient;
import mk.earthquake.api.client.dto.UsgsFeatureDto;
import mk.earthquake.api.client.dto.UsgsGeoJsonResponse;
import mk.earthquake.api.client.dto.UsgsGeometryDto;
import mk.earthquake.api.client.dto.UsgsPropertiesDto;
import mk.earthquake.api.config.EarthquakeFilterProperties;
import mk.earthquake.api.domain.EarthquakeEvent;
import mk.earthquake.api.repository.EarthquakeEventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EarthquakeApplicationService {

    private final UsgsEarthquakeClient usgsEarthquakeClient;
    private final EarthquakeEventRepository earthquakeEventRepository;
    private final EarthquakeFilterProperties filterProperties;

    public EarthquakeApplicationService(
            UsgsEarthquakeClient usgsEarthquakeClient,
            EarthquakeEventRepository earthquakeEventRepository,
            EarthquakeFilterProperties filterProperties
    ) {
        this.usgsEarthquakeClient = usgsEarthquakeClient;
        this.earthquakeEventRepository = earthquakeEventRepository;
        this.filterProperties = filterProperties;
    }

    @Transactional
    public SyncResult syncEarthquakes(Instant after) {
        UsgsGeoJsonResponse response = usgsEarthquakeClient.fetchLatestEarthquakes();
        List<UsgsFeatureDto> features = Objects.requireNonNullElse(response.features(), List.of());

        List<EarthquakeEvent> validAndFilteredEvents = new ArrayList<>();
        int filteredOutCount = 0;

        for (UsgsFeatureDto feature : features) {
            EarthquakeEvent event = toEntity(feature);
            if (event == null) {
                filteredOutCount++;
                continue;
            }

            if (event.getMagnitude() <= filterProperties.getMinMagnitude()) {
                filteredOutCount++;
                continue;
            }

            if (after != null && !event.getEventTime().isAfter(after)) {
                filteredOutCount++;
                continue;
            }

            validAndFilteredEvents.add(event);
        }

        earthquakeEventRepository.deleteAllInBatch();
        earthquakeEventRepository.saveAll(validAndFilteredEvents);

        return new SyncResult(
                features.size(),
                validAndFilteredEvents.size(),
                filteredOutCount,
                after
        );
    }

    private EarthquakeEvent toEntity(UsgsFeatureDto feature) {
        if (feature == null || feature.id() == null || feature.properties() == null) {
            return null;
        }

        UsgsPropertiesDto props = feature.properties();
        if (props.mag() == null || props.time() == null) {
            return null;
        }

        EarthquakeEvent event = new EarthquakeEvent();
        event.setUsgsEventId(feature.id());
        event.setMagnitude(props.mag());
        event.setMagType(props.magType());
        event.setPlace(props.place());
        event.setTitle(props.title());
        event.setEventTime(Instant.ofEpochMilli(props.time()));

        UsgsGeometryDto geometry = feature.geometry();
        if (geometry != null && geometry.coordinates() != null && geometry.coordinates().size() >= 2) {
            event.setLongitude(geometry.coordinates().get(0));
            event.setLatitude(geometry.coordinates().get(1));
            if (geometry.coordinates().size() >= 3) {
                event.setDepth(geometry.coordinates().get(2));
            }
        }

        return event;
    }
}


