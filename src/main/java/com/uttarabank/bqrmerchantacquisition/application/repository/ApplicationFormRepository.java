package com.uttarabank.bqrmerchantacquisition.application.repository;

import com.uttarabank.bqrmerchantacquisition.domain.application.ApplicationFormDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ApplicationFormRepository extends JpaRepository<ApplicationFormDocument, Long> {
    Optional<ApplicationFormDocument> findByApplicationId(Long applicationId);
}
