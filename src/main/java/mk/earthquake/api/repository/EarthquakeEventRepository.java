package mk.earthquake.api.repository;

import java.time.Instant;
import java.util.List;

import mk.earthquake.api.domain.EarthquakeEvent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EarthquakeEventRepository extends JpaRepository<EarthquakeEvent, Long> {

    List<EarthquakeEvent> findAllByOrderByEventTimeDesc();

    List<EarthquakeEvent> findByMagnitudeGreaterThanOrderByEventTimeDesc(Double minMagnitude);

    List<EarthquakeEvent> findByEventTimeAfterOrderByEventTimeDesc(Instant after);

    List<EarthquakeEvent> findByEventTimeAfterAndMagnitudeGreaterThanOrderByEventTimeDesc(Instant after, Double minMagnitude);
}

