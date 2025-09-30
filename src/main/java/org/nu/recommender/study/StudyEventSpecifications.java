package org.nu.recommender.study;

import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;
import java.util.Collection;

public class StudyEventSpecifications {

    public StudyEventSpecifications() {
    }

    public static Specification<StudyEvent> between(Instant start, Instant end) {
        return (root, cq, cb) -> {
            if (start != null && end != null) return cb.between(root.get("timestamp"), start, end);
            if (start != null) return cb.greaterThanOrEqualTo(root.get("timestamp"), start);
            if (end != null) return cb.lessThanOrEqualTo(root.get("timestamp"), end);
            return cb.conjunction();
        };
    }

    public static Specification<StudyEvent> actionIn(Collection<String> actions) {
        return (root, cq, cb) -> (actions == null || actions.isEmpty())
                ? cb.conjunction()
                : root.get("action").in(actions);
    }

    public static Specification<StudyEvent> participantEquals(String participantId) {
        return (root, cq, cb) -> (participantId == null || participantId.isBlank())
                ? cb.conjunction()
                : cb.equal(root.get("participantId"), participantId);
    }

    public static Specification<StudyEvent> sessionEquals(String sessionId) {
        return (root, cq, cb) -> (sessionId == null || sessionId.isBlank())
                ? cb.conjunction()
                : cb.equal(root.get("sessionId"), sessionId);
    }

    public static Specification<StudyEvent> taskEquals(String taskId) {
        return (root, cq, cb) -> (taskId == null || taskId.isBlank())
                ? cb.conjunction()
                : cb.equal(root.get("taskId"), taskId);
    }
}
