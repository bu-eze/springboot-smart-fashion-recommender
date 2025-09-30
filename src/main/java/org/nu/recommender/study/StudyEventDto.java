package org.nu.recommender.study;

import java.time.Instant;
import java.util.Map;

public record StudyEventDto(
        String participantId,
        String sessionId,
        String taskId,
        String action,
        String target,
        String studyVersion,
        String appVersion,
        Instant timestamp,
        Map<String, Object> metadata
) {}
