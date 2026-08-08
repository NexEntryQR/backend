package com.eventaccess.controller;

import com.eventaccess.dto.attendance.ScanRequest;
import com.eventaccess.dto.attendance.ScanResponse;
import com.eventaccess.service.AttendanceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class AttendanceController {

    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    @PostMapping("/gates/{gateId}/scan")
    @ResponseStatus(HttpStatus.CREATED)
    ScanResponse scan(@PathVariable Long gateId, @Valid @RequestBody ScanRequest request) {
        return attendanceService.scan(gateId, request);
    }
}
