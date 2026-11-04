package com.uttarabank.bqrmerchantacquisition.requisition.repository;

import com.uttarabank.bqrmerchantacquisition.domain.requisition.RequisitionStatus;
import com.uttarabank.bqrmerchantacquisition.domain.requisition.RollPaperRequisition;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RollPaperRequisitionRepository extends JpaRepository<RollPaperRequisition, Long> {

    Optional<RollPaperRequisition> findByRequisitionNo(String requisitionNo);

    long countByStatus(RequisitionStatus status);

    @Query("SELECT r FROM RollPaperRequisition r WHERE " +
           "(:branchId IS NULL OR r.branch.id = :branchId) AND " +
           "(:status IS NULL OR r.status = :status) AND " +
           "(:search IS NULL OR LOWER(r.requisitionNo) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(r.merchantName) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<RollPaperRequisition> searchRequisitions(@Param("branchId") Long branchId,
                                                  @Param("status") RequisitionStatus status,
                                                  @Param("search") String search,
                                                  Pageable pageable);
}

