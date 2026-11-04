package com.uttarabank.bqrmerchantacquisition.branch.repository;

import com.uttarabank.bqrmerchantacquisition.domain.branch.Branch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BranchRepository extends JpaRepository<Branch, Long> {

    Optional<Branch> findByBranchCode(String branchCode);

    boolean existsByBranchCode(String branchCode);

    List<Branch> findByStatusTrue();

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("DELETE FROM Branch b WHERE b.id IN :ids")
    int deleteByIdsIn(@Param("ids") List<Long> ids);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("DELETE FROM Branch b WHERE b.id = :id")
    int deleteByIdDirect(@Param("id") Long id);
}
