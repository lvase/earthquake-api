package mk.earthquake.api.service;

import java.time.Instant;
import java.util.List;

import mk.earthquake.api.domain.EarthquakeEvent;
import mk.earthquake.api.exception.EarthquakeNotFoundException;
import mk.earthquake.api.repository.EarthquakeEventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EarthquakeDomainService {

    private final EarthquakeEventRepository earthquakeEventRepository;

    public EarthquakeDomainService(EarthquakeEventRepository earthquakeEventRepository) {
        this.earthquakeEventRepository = earthquakeEventRepository;
    }

    @Transactional(readOnly = true)
    public List<EarthquakeEvent> getEarthquakes(Instant after, Double minMagnitude) {
        if (after != null && minMagnitude != null) {
            return earthquakeEventRepository.findByEventTimeAfterAndMagnitudeGreaterThanOrderByEventTimeDesc(after, minMagnitude);
        }

        if (after != null) {
            return earthquakeEventRepository.findByEventTimeAfterOrderByEventTimeDesc(after);
        }

        if (minMagnitude != null) {
            return earthquakeEventRepository.findByMagnitudeGreaterThanOrderByEventTimeDesc(minMagnitude);
        }

        return earthquakeEventRepository.findAllByOrderByEventTimeDesc();
    }

    @Transactional
    public void deleteById(Long id) {
        EarthquakeEvent event = earthquakeEventRepository.findById(id)
                .orElseThrow(() -> new EarthquakeNotFoundException(id));
        earthquakeEventRepository.delete(event);
    }
}


