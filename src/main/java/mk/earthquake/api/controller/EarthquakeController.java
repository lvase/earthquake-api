package mk.earthquake.api.controller;

import java.time.Instant;
import java.util.List;

import mk.earthquake.api.controller.dto.EarthquakeResponse;
import mk.earthquake.api.controller.dto.SyncResponse;
import mk.earthquake.api.service.EarthquakeApplicationService;
import mk.earthquake.api.service.EarthquakeDomainService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/earthquakes")
@Validated
public class EarthquakeController {

    private final EarthquakeApplicationService earthquakeApplicationService;
    private final EarthquakeDomainService earthquakeDomainService;

    public EarthquakeController(
            EarthquakeApplicationService earthquakeApplicationService,
            EarthquakeDomainService earthquakeDomainService
    ) {
        this.earthquakeApplicationService = earthquakeApplicationService;
        this.earthquakeDomainService = earthquakeDomainService;
    }

    @PostMapping("/sync")
    public SyncResponse syncEarthquakes(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            Instant after
    ) {
        return SyncResponse.from(earthquakeApplicationService.syncEarthquakes(after));
    }

    @GetMapping
    public List<EarthquakeResponse> getEarthquakes(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            Instant after,
            @RequestParam(required = false) Double minMagnitude
    ) {
        return earthquakeDomainService.getEarthquakes(after, minMagnitude)
                .stream()
                .map(EarthquakeResponse::from)
                .toList();
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEarthquake(@PathVariable Long id) {
        earthquakeDomainService.deleteById(id);
    }
}

