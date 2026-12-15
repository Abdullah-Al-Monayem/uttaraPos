package com.uttarabank.bqrmerchantacquisition.export.repository;

import com.uttarabank.bqrmerchantacquisition.export.domain.ItclFormOverride;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ItclFormOverrideRepository extends JpaRepository<ItclFormOverride, Long> {
    Optional<ItclFormOverride> findByApplicationId(Long applicationId);
}
