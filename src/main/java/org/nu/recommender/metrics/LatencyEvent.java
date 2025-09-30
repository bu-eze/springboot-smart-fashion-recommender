package org.nu.recommender.metrics;

import jakarta.persistence.*;
import lombok.Getter; import lombok.Setter;
import java.time.Instant;

@Entity @Table(name = "latencyEvent")
@Getter @Setter
public class LatencyEvent {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String method;
    private String uri;
    private String queryString;
    private Integer status;
    private Long durationMs;
    private Instant timestamp;
}
