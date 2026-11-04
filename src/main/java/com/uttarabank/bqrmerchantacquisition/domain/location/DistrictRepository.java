package com.uttarabank.bqrmerchantacquisition.domain.location;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DistrictRepository extends JpaRepository<District, Long> {

    List<District> findAllByOrderByDistrictNameAsc();

    List<District> findByDivisionIdOrderByDistrictNameAsc(Long divisionId);

    Optional<District> findByDistrictNameIgnoreCase(String districtName);

    Optional<District> findByDistrictCode(String districtCode);
}
