package mk.earthquake.api.client.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record UsgsGeoJsonResponse(List<UsgsFeatureDto> features) {
}

