package com.uttarabank.bqrmerchantacquisition.application.repository;

import com.uttarabank.bqrmerchantacquisition.domain.application.ApplicationDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApplicationDocumentRepository extends JpaRepository<ApplicationDocument, Long> {

    List<ApplicationDocument> findByApplicationId(Long applicationId);

    Optional<ApplicationDocument> findByApplicationIdAndDocumentType(Long applicationId, String documentType);

    void deleteByApplicationIdAndDocumentType(Long applicationId, String documentType);

    void deleteByApplicationId(Long applicationId);
}

