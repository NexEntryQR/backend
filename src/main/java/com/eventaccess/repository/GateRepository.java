package com.eventaccess.repository;

import com.eventaccess.entity.Gate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GateRepository extends JpaRepository<Gate, Long> {

    List<Gate> findByZoneId(Long zoneId);

    List<Gate> findByZoneEventId(Long eventId);

    boolean existsByZoneId(Long zoneId);
}
