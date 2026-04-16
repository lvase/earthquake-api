package mk.earthquake.api.domain;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(
        name = "earthquake_events",
        indexes = {
                @Index(name = "idx_earthquake_event_time", columnList = "event_time"),
                @Index(name = "idx_earthquake_magnitude", columnList = "magnitude"),
                @Index(name = "idx_earthquake_usgs_id", columnList = "usgs_event_id", unique = true)
        }
)
@Getter
@Setter
public class EarthquakeEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "usgs_event_id", nullable = false, unique = true, length = 64)
    private String usgsEventId;

    @Column(nullable = false)
    private Double magnitude;

    @Column(name = "mag_type", length = 32)
    private String magType;

    @Column(length = 512)
    private String place;

    @Column(length = 512)
    private String title;

    @Column(name = "event_time", nullable = false)
    private Instant eventTime;

    @Column
    private Double latitude;

    @Column
    private Double longitude;

    @Column
    private Double depth;

}

