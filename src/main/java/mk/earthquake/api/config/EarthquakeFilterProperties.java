package mk.earthquake.api.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "earthquake.filter")
public class EarthquakeFilterProperties {

    @Getter
    @Setter
    private double minMagnitude = 2.0;
}

