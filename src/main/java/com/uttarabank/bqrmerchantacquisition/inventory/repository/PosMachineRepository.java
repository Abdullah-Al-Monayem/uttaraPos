package com.uttarabank.bqrmerchantacquisition.inventory.repository;

import com.uttarabank.bqrmerchantacquisition.domain.inventory.PosMachine;
import com.uttarabank.bqrmerchantacquisition.domain.inventory.PosMachineStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PosMachineRepository extends JpaRepository<PosMachine, Long> {

    Optional<PosMachine> findBySerialNumber(String serialNumber);

    boolean existsBySerialNumber(String serialNumber);

    List<PosMachine> findByStatus(PosMachineStatus status);

    long countByStatus(PosMachineStatus status);

    @org.springframework.data.jpa.repository.EntityGraph(attributePaths = {"allocatedSimCard", "allocatedTerminal", "allocatedTerminal.application"})
    @Query("SELECT p FROM PosMachine p WHERE " +
           "(:status IS NULL OR p.status = :status) AND " +
           "(:search IS NULL OR :search = '' OR " +
           "LOWER(p.serialNumber) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(p.modelName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "(p.brand IS NOT NULL AND LOWER(p.brand) LIKE LOWER(CONCAT('%', :search, '%'))))")
    Page<PosMachine> searchMachines(@Param("status") PosMachineStatus status,
                                    @Param("search") String search,
                                    Pageable pageable);
}

