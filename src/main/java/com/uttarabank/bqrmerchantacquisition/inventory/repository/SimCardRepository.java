package com.uttarabank.bqrmerchantacquisition.inventory.repository;

import com.uttarabank.bqrmerchantacquisition.domain.inventory.SimCard;
import com.uttarabank.bqrmerchantacquisition.domain.inventory.SimCardStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SimCardRepository extends JpaRepository<SimCard, Long> {

    Optional<SimCard> findByMobileNumber(String mobileNumber);

    Optional<SimCard> findByIccid(String iccid);

    boolean existsByMobileNumber(String mobileNumber);

    boolean existsByIccid(String iccid);

    List<SimCard> findByStatus(SimCardStatus status);

    long countByStatus(SimCardStatus status);

    @org.springframework.data.jpa.repository.EntityGraph(attributePaths = {"allocatedPosMachine"})
    @Query("SELECT s FROM SimCard s WHERE " +
           "(:status IS NULL OR s.status = :status) AND " +
           "(:operator IS NULL OR :operator = '' OR LOWER(s.operator) = LOWER(:operator)) AND " +
           "(:search IS NULL OR :search = '' OR " +
           "LOWER(s.mobileNumber) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(s.iccid) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<SimCard> searchSimCards(@Param("status") SimCardStatus status,
                                 @Param("operator") String operator,
                                 @Param("search") String search,
                                 Pageable pageable);
}

