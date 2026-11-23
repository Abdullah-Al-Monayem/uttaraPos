package com.uttarabank.bqrmerchantacquisition.zone.repository;

import com.uttarabank.bqrmerchantacquisition.domain.zone.Zone;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ZoneRepository extends JpaRepository<Zone, Long> {

    Optional<Zone> findByZoneCode(String zoneCode);

    boolean existsByZoneCode(String zoneCode);

    boolean existsByZoneCodeAndIdNot(String zoneCode, Long id);

    List<Zone> findByStatusTrueOrderByZoneNameAsc();

    List<Zone> findAllByOrderByZoneCodeAsc();
}
