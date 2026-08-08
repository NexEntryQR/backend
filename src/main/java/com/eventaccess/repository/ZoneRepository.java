package com.eventaccess.repository;

import com.eventaccess.entity.Zone;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ZoneRepository extends JpaRepository<Zone, Long> {

    List<Zone> findByEventId(Long eventId);

    boolean existsByEventId(Long eventId);

    boolean existsByEventIdAndNameIgnoreCase(Long eventId, String name);

    Optional<Zone> findByEventIdAndNameIgnoreCase(Long eventId, String name);

    boolean existsByEventIdAndRegularTrue(Long eventId);

    Optional<Zone> findByEventIdAndRegularTrue(Long eventId);
}
