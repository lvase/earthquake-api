package mk.earthquake.api.config;

import java.net.URI;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "usgs.api")
public class UsgsApiProperties {

    @Getter
    @Setter
    private URI url;

}

