CREATE TABLE IF NOT EXISTS latencyEvent (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    method VARCHAR(8) NOT NULL,
    uri VARCHAR(255) NOT NULL,
    queryString VARCHAR(1024),
    status INT,
    durationMs BIGINT NOT NULL,
    timestamp TIMESTAMP NULL,
    INDEX idx_latency_ts (timestamp),
    INDEX idx_latency_uri (uri)
    );
