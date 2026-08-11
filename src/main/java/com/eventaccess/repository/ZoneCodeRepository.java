package com.eventaccess.repository;

import com.eventaccess.entity.ZoneCode;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ZoneCodeRepository extends JpaRepository<ZoneCode, Long> {

    Optional<ZoneCode> findByEventIdAndCode(Long eventId, int code);

    boolean existsByCurrentZoneId(Long zoneId);

    void deleteByZoneId(Long zoneId);

    @Query("SELECT COALESCE(MAX(zc.code), 99) FROM ZoneCode zc WHERE zc.event.id = :eventId")
    int findMaxCodeByEventId(@Param("eventId") Long eventId);
}
