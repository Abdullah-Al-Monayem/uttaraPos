package com.uttarabank.bqrmerchantacquisition.application.repository;

import com.uttarabank.bqrmerchantacquisition.domain.application.Application;
import com.uttarabank.bqrmerchantacquisition.domain.application.ApplicationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ApplicationRepository extends JpaRepository<Application, Long>, JpaSpecificationExecutor<Application> {

        // Redeclaring the inherited Specification findAll with an EntityGraph fetches branch/
        // createdBy/updatedBy in the same query as the main paginated SELECT, instead of one
        // lazy-load query per distinct value per page (N+1). "terminals" is deliberately left
        // out here even though other EntityGraphs below include it - it's a @OneToMany
        // collection, and fetching a collection together with a Pageable forces Hibernate to
        // pull the whole table into memory and paginate there instead of in SQL.
        @EntityGraph(attributePaths = { "branch", "createdBy", "updatedBy" })
        @Override
        Page<Application> findAll(Specification<Application> spec, Pageable pageable);

        @EntityGraph(attributePaths = { "branch", "createdBy", "updatedBy", "terminals" })
        Optional<Application> findById(Long id);

        @EntityGraph(attributePaths = { "branch", "createdBy", "updatedBy" })
        Optional<Application> findByApplicationNo(String applicationNo);

        @Query("SELECT a.applicationNo FROM Application a WHERE a.applicationNo LIKE CONCAT(:prefix, '%') ORDER BY a.id DESC LIMIT 1")
        Optional<String> findLatestApplicationNoByPrefix(@Param("prefix") String prefix);

        boolean existsByApplicationNo(String applicationNo);

        boolean existsBySettlementAccount(String settlementAccount);

        boolean existsBySettlementAccountAndIdNot(String settlementAccount, Long id);

        @EntityGraph(attributePaths = { "branch", "createdBy", "updatedBy", "terminals" })
        List<Application> findByBranchIdOrderByCreatedAtDesc(Long branchId);

        @EntityGraph(attributePaths = { "branch", "createdBy", "updatedBy", "terminals" })
        List<Application> findByStatusOrderByCreatedAtDesc(ApplicationStatus status);

        @EntityGraph(attributePaths = { "branch", "createdBy", "updatedBy", "terminals" })
        @Query("SELECT DISTINCT a FROM Application a JOIN a.terminals t WHERE a.status = com.uttarabank.bqrmerchantacquisition.domain.application.ApplicationStatus.APPROVED OR t.status = com.uttarabank.bqrmerchantacquisition.domain.application.TerminalStatus.APPROVED ORDER BY a.createdAt DESC")
        List<Application> findApprovedApplicationsForExport();

        @Query("SELECT COUNT(DISTINCT a) FROM Application a JOIN a.terminals t WHERE a.status = com.uttarabank.bqrmerchantacquisition.domain.application.ApplicationStatus.APPROVED OR t.status = com.uttarabank.bqrmerchantacquisition.domain.application.TerminalStatus.APPROVED")
        long countApprovedApplicationsForExport();

        @EntityGraph(attributePaths = { "branch", "createdBy", "updatedBy", "terminals" })
        List<Application> findTop10ByOrderByCreatedAtDesc();

        @EntityGraph(attributePaths = { "branch", "createdBy", "updatedBy", "terminals" })
        List<Application> findTop10ByStatusNotOrderByCreatedAtDesc(ApplicationStatus status);

        @EntityGraph(attributePaths = { "branch", "createdBy", "updatedBy", "terminals" })
        List<Application> findTop10ByStatusNotInOrderByCreatedAtDesc(java.util.Collection<ApplicationStatus> statuses);

        @EntityGraph(attributePaths = { "branch", "createdBy", "updatedBy", "terminals" })
        List<Application> findTop10ByBranchIdOrderByCreatedAtDesc(Long branchId);

        long countByStatus(ApplicationStatus status);

        long countByStatusNotIn(java.util.Collection<ApplicationStatus> statuses);

        long countByBranchIdAndStatus(Long branchId, ApplicationStatus status);

        long countByBranchId(Long branchId);

        @Query("SELECT a.status, COUNT(a) FROM Application a GROUP BY a.status")
        List<Object[]> countGroupedByStatus();

        @Query("SELECT a.status, COUNT(a) FROM Application a WHERE a.branch.id = :branchId GROUP BY a.status")
        List<Object[]> countGroupedByStatusAndBranchId(@Param("branchId") Long branchId);

        @Query("SELECT a.status, CASE WHEN a.processingSubStatus IS NOT NULL THEN true ELSE false END, COUNT(a) " +
               "FROM Application a GROUP BY a.status, CASE WHEN a.processingSubStatus IS NOT NULL THEN true ELSE false END")
        List<Object[]> countGroupedByMainStatusComponents();

        @Query("SELECT a.status, CASE WHEN a.processingSubStatus IS NOT NULL THEN true ELSE false END, COUNT(a) " +
               "FROM Application a WHERE a.branch.id = :branchId " +
               "GROUP BY a.status, CASE WHEN a.processingSubStatus IS NOT NULL THEN true ELSE false END")
        List<Object[]> countGroupedByMainStatusComponentsAndBranchId(@Param("branchId") Long branchId);

        @Query("SELECT COUNT(a) FROM Application a WHERE a.createdBy.id = :userId OR a.updatedBy.id = :userId")
        long countByUserId(@Param("userId") Long userId);

        @Query("SELECT a.branch.id, COUNT(a) FROM Application a " +
                        "WHERE a.status <> com.uttarabank.bqrmerchantacquisition.domain.application.ApplicationStatus.DRAFT "
                        +
                        "AND a.createdAt >= :start AND a.createdAt < :end GROUP BY a.branch.id")
        List<Object[]> countSubmittedGroupedByBranch(@Param("start") LocalDateTime start,
                        @Param("end") LocalDateTime end);

        @Query("SELECT a.branch.id, COUNT(t) FROM Application a JOIN a.terminals t " +
                        "WHERE a.createdAt >= :start AND a.createdAt < :end GROUP BY a.branch.id")
        List<Object[]> countTerminalsForApplicationsInPeriodGroupedByBranch(@Param("start") LocalDateTime start,
                        @Param("end") LocalDateTime end);

        @Query("SELECT a.branch.id, COUNT(t) FROM Application a JOIN a.terminals t " +
                        "WHERE a.createdAt >= :start AND a.createdAt < :end " +
                        "AND t.status = com.uttarabank.bqrmerchantacquisition.domain.application.TerminalStatus.QR_CODE_DOWNLOADED "
                        +
                        "GROUP BY a.branch.id")
        List<Object[]> countQrDownloadedTerminalsForApplicationsInPeriodGroupedByBranch(
                        @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

        @Query("SELECT a FROM Application a WHERE " +
               "(:branchId IS NULL OR a.branch.id = :branchId) AND " +
               "LOWER(a.merchantName) LIKE LOWER(CONCAT('%', :query, '%')) " +
               "ORDER BY a.merchantName ASC")
        List<Application> searchMerchantsByName(@Param("query") String query, @Param("branchId") Long branchId, org.springframework.data.domain.Pageable pageable);

        @EntityGraph(attributePaths = { "branch", "terminals" })
        @Query("SELECT a FROM Application a WHERE " +
               "(:branchId IS NULL OR a.branch.id = :branchId) AND " +
               "(:search IS NULL OR :search = '' OR " +
               " LOWER(a.merchantName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
               " LOWER(a.applicationNo) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
               " LOWER(a.ownerName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
               " LOWER(a.contactNo) LIKE LOWER(CONCAT('%', :search, '%'))) " +
               "ORDER BY a.merchantName ASC")
        List<Application> findForPosMerchantSummary(@Param("branchId") Long branchId, @Param("search") String search);
}