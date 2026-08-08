package com.eventaccess.dto.attendance;

import com.eventaccess.entity.enums.AttendanceDirection;
import java.time.LocalDateTime;

public record ScanResponse(
    Long attendanceId,
    int code,
    Long zoneId,
    String zoneName,
    Long gateId,
    String gateName,
    AttendanceDirection direction,
    LocalDateTime scannedAt,
    int occupied,
    int capacity
) {
}
