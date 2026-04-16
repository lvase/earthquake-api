package mk.earthquake.api.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record UsgsFeatureDto(
        String id,
        UsgsPropertiesDto properties,
        UsgsGeometryDto geometry
) {
}

