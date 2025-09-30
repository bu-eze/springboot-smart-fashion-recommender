-- Creates a simple table for user-centred study event logs
CREATE TABLE IF NOT EXISTS study_events (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    participantId VARCHAR(64),
    sessionId VARCHAR(64),
    taskId VARCHAR(64),
    action VARCHAR(64) NOT NULL,
    target VARCHAR(255),
    studyVersion VARCHAR(32),
    appVersion VARCHAR(32),
    timestamp TIMESTAMP NULL,
    timestamp_end TIMESTAMP NULL,
    metadataJson JSON,
    INDEX idx_study_participant (participantId),
    INDEX idx_study_session (sessionId),
    INDEX idx_study_action_ts (action, timestamp)
    );
