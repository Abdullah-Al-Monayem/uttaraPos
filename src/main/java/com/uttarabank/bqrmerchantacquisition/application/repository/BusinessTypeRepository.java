package com.uttarabank.bqrmerchantacquisition.application.repository;

import com.uttarabank.bqrmerchantacquisition.domain.application.BusinessType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BusinessTypeRepository extends JpaRepository<BusinessType, Long> {

    Optional<BusinessType> findByDescriptionIgnoreCase(String description);
}
