package mk.earthquake.api.service;

import java.time.Instant;
import java.util.List;

import mk.earthquake.api.client.UsgsEarthquakeClient;
import mk.earthquake.api.client.dto.UsgsFeatureDto;
import mk.earthquake.api.client.dto.UsgsGeoJsonResponse;
import mk.earthquake.api.client.dto.UsgsGeometryDto;
import mk.earthquake.api.client.dto.UsgsPropertiesDto;
import mk.earthquake.api.repository.EarthquakeEventRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.mockito.BDDMockito.given;

@SpringBootTest
class EarthquakeApplicationServiceIntegrationTest {

    @Autowired
    private EarthquakeApplicationService earthquakeApplicationService;

    @Autowired
    private EarthquakeEventRepository earthquakeEventRepository;

    @MockitoBean
    private UsgsEarthquakeClient usgsEarthquakeClient;

    @Test
    void shouldFilterAndReplaceDatabaseData() {
        UsgsFeatureDto validFeature = new UsgsFeatureDto(
                "usgs-1",
                new UsgsPropertiesDto(3.5, "ml", "Skopje", "M 3.5 - Skopje", 1_700_000_100_000L),
                new UsgsGeometryDto(List.of(21.43, 41.99, 8.0))
        );

        UsgsFeatureDto belowMinMagnitude = new UsgsFeatureDto(
                "usgs-2",
                new UsgsPropertiesDto(1.5, "ml", "Bitola", "M 1.5 - Bitola", 1_700_000_200_000L),
                new UsgsGeometryDto(List.of(21.3, 41.0, 10.0))
        );

        UsgsFeatureDto missingMagnitude = new UsgsFeatureDto(
                "usgs-3",
                new UsgsPropertiesDto(null, "ml", "Ohrid", "Unknown", 1_700_000_300_000L),
                new UsgsGeometryDto(List.of(20.8, 41.1, 5.0))
        );

        given(usgsEarthquakeClient.fetchLatestEarthquakes())
                .willReturn(new UsgsGeoJsonResponse(List.of(validFeature, belowMinMagnitude, missingMagnitude)));

        SyncResult result = earthquakeApplicationService.syncEarthquakes(Instant.ofEpochMilli(1_700_000_000_000L));

        Assertions.assertEquals(3, result.fetchedCount());
        Assertions.assertEquals(1, result.storedCount());
        Assertions.assertEquals(2, result.filteredOutCount());
        Assertions.assertEquals(1, earthquakeEventRepository.count());

        UsgsFeatureDto secondFeature = new UsgsFeatureDto(
                "usgs-4",
                new UsgsPropertiesDto(4.0, "ml", "Tetovo", "M 4.0 - Tetovo", 1_700_000_400_000L),
                new UsgsGeometryDto(List.of(20.96, 42.01, 12.0))
        );

        given(usgsEarthquakeClient.fetchLatestEarthquakes())
                .willReturn(new UsgsGeoJsonResponse(List.of(secondFeature)));

        earthquakeApplicationService.syncEarthquakes(null);

        Assertions.assertEquals(1, earthquakeEventRepository.count());
        Assertions.assertEquals("usgs-4", earthquakeEventRepository.findAll().getFirst().getUsgsEventId());
    }
}


