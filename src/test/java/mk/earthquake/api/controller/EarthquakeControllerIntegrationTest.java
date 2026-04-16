package mk.earthquake.api.controller;

import java.time.Instant;
import java.util.List;

import mk.earthquake.api.domain.EarthquakeEvent;
import mk.earthquake.api.exception.EarthquakeNotFoundException;
import mk.earthquake.api.service.EarthquakeApplicationService;
import mk.earthquake.api.service.EarthquakeDomainService;
import mk.earthquake.api.service.SyncResult;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EarthquakeController.class)
@Import(GlobalExceptionHandler.class)
class EarthquakeControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EarthquakeApplicationService earthquakeApplicationService;

    @MockitoBean
    private EarthquakeDomainService earthquakeDomainService;

    @Test
    void syncEndpointShouldReturnSyncStats() throws Exception {
        Instant after = Instant.parse("2026-01-01T00:00:00Z");
        given(earthquakeApplicationService.syncEarthquakes(after))
                .willReturn(new SyncResult(12, 5, 7, after));

        mockMvc.perform(post("/api/earthquakes/sync")
                        .queryParam("after", "2026-01-01T00:00:00Z")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fetchedCount").value(12))
                .andExpect(jsonPath("$.storedCount").value(5))
                .andExpect(jsonPath("$.filteredOutCount").value(7))
                .andExpect(jsonPath("$.after").value("2026-01-01T00:00:00Z"));
    }

    @Test
    void getEndpointShouldReturnMappedEarthquakes() throws Exception {
        EarthquakeEvent event = new EarthquakeEvent();
        event.setUsgsEventId("usgs-123");
        event.setMagnitude(4.2);
        event.setMagType("ml");
        event.setPlace("Skopje");
        event.setTitle("M 4.2 - Skopje");
        event.setEventTime(Instant.parse("2026-01-01T12:00:00Z"));
        event.setLatitude(41.99);
        event.setLongitude(21.43);
        event.setDepth(10.0);

        given(earthquakeDomainService.getEarthquakes(
                Instant.parse("2026-01-01T00:00:00Z"),
                3.0
        )).willReturn(List.of(event));

        mockMvc.perform(get("/api/earthquakes")
                        .queryParam("after", "2026-01-01T00:00:00Z")
                        .queryParam("minMagnitude", "3.0")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].usgsEventId").value("usgs-123"))
                .andExpect(jsonPath("$[0].magnitude").value(4.2))
                .andExpect(jsonPath("$[0].place").value("Skopje"))
                .andExpect(jsonPath("$[0].eventTime").value("2026-01-01T12:00:00Z"));
    }

    @Test
    void deleteEndpointShouldReturnNoContent() throws Exception {
        mockMvc.perform(delete("/api/earthquakes/{id}", 5L))
                .andExpect(status().isNoContent());
    }

    @Test
    void invalidQueryParamShouldReturnBadRequest() throws Exception {
        mockMvc.perform(get("/api/earthquakes")
                        .queryParam("minMagnitude", "not-a-number"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void deletingMissingEarthquakeShouldReturnNotFound() throws Exception {
        willThrow(new EarthquakeNotFoundException(99L))
                .given(earthquakeDomainService)
                .deleteById(eq(99L));

        mockMvc.perform(delete("/api/earthquakes/{id}", 99L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Earthquake with id 99 was not found"));
    }
}

