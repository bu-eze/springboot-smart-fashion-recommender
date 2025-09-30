package org.nu.recommender.metrics;

import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;

public class LatencySpecifications {

    private LatencySpecifications() {

    }

    public static Specification<LatencyEvent> between(Instant start, Instant end){
        return (root,cq,cb) -> {
            if (start != null && end != null) return cb.between(root.get("timestamp"), start, end);
            if (start != null) return cb.greaterThanOrEqualTo(root.get("timestamp"), start);
            if (end != null) return cb.lessThanOrEqualTo(root.get("timestamp"), end);
            return cb.conjunction();
        };
    }

    public static Specification<LatencyEvent> uriStartsWith(String prefix){
        return (root,cq,cb) -> (prefix == null || prefix.isBlank())
                ? cb.conjunction()
                : cb.like(root.get("uri"), prefix + "%");
    }

}
