CREATE TABLE zone_code (
    id BIGINT NOT NULL AUTO_INCREMENT,
    event_id BIGINT NOT NULL,
    zone_id BIGINT NOT NULL,
    code INT NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_zonecode_event FOREIGN KEY (event_id) REFERENCES event (id),
    CONSTRAINT fk_zonecode_zone FOREIGN KEY (zone_id) REFERENCES zone (id),
    CONSTRAINT uq_zonecode_event_code UNIQUE (event_id, code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE attendance (
    id BIGINT NOT NULL AUTO_INCREMENT,
    zone_code_id BIGINT NOT NULL,
    gate_id BIGINT NOT NULL,
    scanned_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_attendance_zonecode FOREIGN KEY (zone_code_id) REFERENCES zone_code (id),
    CONSTRAINT fk_attendance_gate FOREIGN KEY (gate_id) REFERENCES gate (id),
    CONSTRAINT uq_attendance_zonecode UNIQUE (zone_code_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
