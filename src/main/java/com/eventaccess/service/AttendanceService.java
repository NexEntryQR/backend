package com.eventaccess.service;

import com.eventaccess.dto.attendance.ScanRequest;
import com.eventaccess.dto.attendance.ScanResponse;

public interface AttendanceService {

    ScanResponse scan(Long gateId, ScanRequest request);
}
