ALTER TABLE zone_code
    ADD COLUMN current_zone_id BIGINT NULL,
    ADD COLUMN version BIGINT NOT NULL DEFAULT 0,
    ADD CONSTRAINT fk_zonecode_current_zone FOREIGN KEY (current_zone_id) REFERENCES zone (id);

ALTER TABLE attendance
    ADD COLUMN direction ENUM('IN', 'OUT') NOT NULL,
    DROP INDEX uq_attendance_zonecode,
    ADD INDEX idx_attendance_zonecode (zone_code_id);
