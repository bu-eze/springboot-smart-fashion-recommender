package org.nu.recommender.study;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Setter
@Getter
@Entity
@Table(name = "study_events", indexes = {
        @Index(name = "idx_study_participant", columnList = "participantId"),
        @Index(name = "idx_study_session", columnList = "sessionId"),
        @Index(name = "idx_study_action_ts", columnList = "action,timestamp"),
})
public class StudyEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String participantId;
    private String sessionId;
    private String taskId;
    private String action;
    private String target;
    private String studyVersion;
    private String appVersion;
    private Instant timestamp;
    private Instant timestamp_end;

    @Lob
    @Column(columnDefinition = "json")
    private String metadataJson;

}
