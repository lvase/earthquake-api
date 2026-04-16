package mk.earthquake.api.client;

import java.util.Objects;

import mk.earthquake.api.client.dto.UsgsGeoJsonResponse;
import mk.earthquake.api.config.UsgsApiProperties;
import mk.earthquake.api.exception.ExternalApiException;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class UsgsEarthquakeClient {

    private final RestClient restClient;
    private final UsgsApiProperties usgsApiProperties;

    public UsgsEarthquakeClient(UsgsApiProperties usgsApiProperties, RestClient.Builder restClientBuilder) {
        this.usgsApiProperties = usgsApiProperties;
        this.restClient = restClientBuilder.build();
    }

    public UsgsGeoJsonResponse fetchLatestEarthquakes() {
        try {
            UsgsGeoJsonResponse body = restClient.get()
                    .uri(usgsApiProperties.getUrl())
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .body(UsgsGeoJsonResponse.class);

            return Objects.requireNonNullElseGet(body, () -> new UsgsGeoJsonResponse(null));
        } catch (RestClientException ex) {
            throw new ExternalApiException("Failed to fetch earthquake data from USGS", ex);
        }
    }
}

