package org.nu.recommender.metrics;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface LatencyEventRepository extends JpaRepository<LatencyEvent, Long>, JpaSpecificationExecutor<LatencyEvent> {

}
