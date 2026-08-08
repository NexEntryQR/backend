package com.eventaccess.repository;

import com.eventaccess.entity.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    boolean existsByZoneCode_ZoneId(Long zoneId);
}
