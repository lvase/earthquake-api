package mk.earthquake.api.service;

import java.time.Instant;
import java.util.List;

import mk.earthquake.api.domain.EarthquakeEvent;
import mk.earthquake.api.repository.EarthquakeEventRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class EarthquakeDomainServiceIntegrationTest {

    @Autowired
    private EarthquakeEventRepository repository;

    @Autowired
    private EarthquakeDomainService earthquakeDomainService;

    @Test
    void shouldReturnRecordsWhenFiltersAreNullAndApplyOptionalFiltersWhenProvided() {
        repository.deleteAllInBatch();

        EarthquakeEvent e1 = new EarthquakeEvent();
        e1.setUsgsEventId("usgs-q-1");
        e1.setMagnitude(2.6);
        e1.setEventTime(Instant.parse("2026-01-01T01:00:00Z"));

        EarthquakeEvent e2 = new EarthquakeEvent();
        e2.setUsgsEventId("usgs-q-2");
        e2.setMagnitude(4.1);
        e2.setEventTime(Instant.parse("2026-01-01T02:00:00Z"));

        repository.saveAll(List.of(e1, e2));

        List<EarthquakeEvent> noFilters = earthquakeDomainService.getEarthquakes(null, null);
        Assertions.assertEquals(2, noFilters.size());
        Assertions.assertEquals("usgs-q-2", noFilters.getFirst().getUsgsEventId());

        List<EarthquakeEvent> minMagnitudeOnly = earthquakeDomainService.getEarthquakes(null, 3.0);
        Assertions.assertEquals(1, minMagnitudeOnly.size());
        Assertions.assertEquals("usgs-q-2", minMagnitudeOnly.getFirst().getUsgsEventId());

        List<EarthquakeEvent> afterOnly = earthquakeDomainService.getEarthquakes(Instant.parse("2026-01-01T01:30:00Z"), null);
        Assertions.assertEquals(1, afterOnly.size());
        Assertions.assertEquals("usgs-q-2", afterOnly.getFirst().getUsgsEventId());
    }
}


