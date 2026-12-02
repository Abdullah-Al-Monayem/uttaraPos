package com.uttarabank.bqrmerchantacquisition.application.repository;

import com.uttarabank.bqrmerchantacquisition.domain.application.Terminal;
import com.uttarabank.bqrmerchantacquisition.domain.application.TerminalStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TerminalRepository extends JpaRepository<Terminal, Long> {

    @org.springframework.data.jpa.repository.Query(
        value = "SELECT t FROM Terminal t " +
                "JOIN FETCH t.application a " +
                "LEFT JOIN FETCH a.branch b " +
                "LEFT JOIN FETCH t.posMachine pm " +
                "WHERE (:branchId IS NULL OR b.id = :branchId) " +
                "AND (:status IS NULL OR t.status = :status) " +
                "AND (:search IS NULL OR :search = '' OR " +
                "     LOWER(a.merchantName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
                "     LOWER(a.applicationNo) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
                "     LOWER(t.terminalName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
                "     LOWER(t.terminalMobileNo) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
                "     LOWER(pm.serialNumber) LIKE LOWER(CONCAT('%', :search, '%')))",
        countQuery = "SELECT COUNT(t) FROM Terminal t " +
                "JOIN t.application a " +
                "LEFT JOIN a.branch b " +
                "LEFT JOIN t.posMachine pm " +
                "WHERE (:branchId IS NULL OR b.id = :branchId) " +
                "AND (:status IS NULL OR t.status = :status) " +
                "AND (:search IS NULL OR :search = '' OR " +
                "     LOWER(a.merchantName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
                "     LOWER(a.applicationNo) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
                "     LOWER(t.terminalName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
                "     LOWER(t.terminalMobileNo) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
                "     LOWER(pm.serialNumber) LIKE LOWER(CONCAT('%', :search, '%')))"
    )
    org.springframework.data.domain.Page<Terminal> searchPosTerminals(
            @org.springframework.data.repository.query.Param("branchId") Long branchId,
            @org.springframework.data.repository.query.Param("status") TerminalStatus status,
            @org.springframework.data.repository.query.Param("search") String search,
            org.springframework.data.domain.Pageable pageable);

    @org.springframework.data.jpa.repository.Query(
        value = "SELECT t FROM Terminal t " +
                "JOIN FETCH t.application a " +
                "LEFT JOIN FETCH a.branch b " +
                "LEFT JOIN FETCH t.posMachine pm " +
                "WHERE (:branchId IS NULL OR b.id = :branchId) " +
                "AND t.status IN :statuses " +
                "AND (:search IS NULL OR :search = '' OR " +
                "     LOWER(a.merchantName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
                "     LOWER(a.applicationNo) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
                "     LOWER(t.terminalName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
                "     LOWER(t.terminalMobileNo) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
                "     LOWER(pm.serialNumber) LIKE LOWER(CONCAT('%', :search, '%'))) " +
                "ORDER BY CASE " +
                "  WHEN t.status = com.uttarabank.bqrmerchantacquisition.domain.application.TerminalStatus.DISPATCHED THEN 1 " +
                "  WHEN t.status = com.uttarabank.bqrmerchantacquisition.domain.application.TerminalStatus.RECEIVED_BY_BRANCH THEN 2 " +
                "  WHEN t.status = com.uttarabank.bqrmerchantacquisition.domain.application.TerminalStatus.ACKNOWLEDGMENT_UPLOADED THEN 3 " +
                "  ELSE 4 END ASC, t.id DESC",
        countQuery = "SELECT COUNT(t) FROM Terminal t " +
                "JOIN t.application a " +
                "LEFT JOIN a.branch b " +
                "LEFT JOIN t.posMachine pm " +
                "WHERE (:branchId IS NULL OR b.id = :branchId) " +
                "AND t.status IN :statuses " +
                "AND (:search IS NULL OR :search = '' OR " +
                "     LOWER(a.merchantName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
                "     LOWER(a.applicationNo) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
                "     LOWER(t.terminalName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
                "     LOWER(t.terminalMobileNo) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
                "     LOWER(pm.serialNumber) LIKE LOWER(CONCAT('%', :search, '%')))"
    )
    org.springframework.data.domain.Page<Terminal> searchBranchReceiveTerminals(
            @org.springframework.data.repository.query.Param("branchId") Long branchId,
            @org.springframework.data.repository.query.Param("statuses") java.util.Collection<TerminalStatus> statuses,
            @org.springframework.data.repository.query.Param("search") String search,
            org.springframework.data.domain.Pageable pageable);

    @org.springframework.data.jpa.repository.Query("SELECT COUNT(t) FROM Terminal t JOIN t.application a WHERE (:branchId IS NULL OR a.branch.id = :branchId) AND t.status = :status")
    long countByBranchAndStatus(@org.springframework.data.repository.query.Param("branchId") Long branchId, @org.springframework.data.repository.query.Param("status") TerminalStatus status);

    @org.springframework.data.jpa.repository.Query("SELECT COUNT(t) FROM Terminal t JOIN t.application a WHERE (:branchId IS NULL OR a.branch.id = :branchId)")
    long countByBranch(@org.springframework.data.repository.query.Param("branchId") Long branchId);

    List<Terminal> findByStatus(TerminalStatus status);

    List<Terminal> findByApplication_Id(Long applicationId);

    boolean existsByTerminalMobileNo(String terminalMobileNo);

    boolean existsByTerminalMobileNoAndIdNot(String terminalMobileNo, Long id);

    boolean existsByTerminalMobileNoAndApplication_IdNot(String terminalMobileNo, Long applicationId);

    boolean existsByTerminalMobileNoAndApplication_SettlementAccount(String terminalMobileNo, String settlementAccount);

    boolean existsByTerminalMobileNoAndApplication_SettlementAccountAndIdNot(String terminalMobileNo, String settlementAccount, Long id);

    boolean existsByTerminalMobileNoAndApplication_SettlementAccountAndApplication_IdNot(String terminalMobileNo, String settlementAccount, Long applicationId);

    boolean existsByTerminalMobileNoAndApplication_Id(String terminalMobileNo, Long applicationId);

    boolean existsByTerminalMobileNoAndApplication_IdAndIdNot(String terminalMobileNo, Long applicationId, Long id);

    @org.springframework.data.jpa.repository.Query("SELECT t FROM Terminal t JOIN FETCH t.application a JOIN FETCH a.branch b WHERE t.status = :status ORDER BY t.id DESC")
    List<Terminal> findByStatusWithDetails(@org.springframework.data.repository.query.Param("status") TerminalStatus status);

    @org.springframework.data.jpa.repository.Query("SELECT t FROM Terminal t JOIN FETCH t.application a JOIN FETCH a.branch b WHERE t.status IN :statuses ORDER BY t.id DESC")
    List<Terminal> findByStatusInWithDetails(@org.springframework.data.repository.query.Param("statuses") java.util.Collection<TerminalStatus> statuses);

    @org.springframework.data.jpa.repository.Query(value = "SELECT " +
            "t.id, a.id as application_id, a.application_no, t.created_at, a.merchant_name, a.owner_name, t.terminal_name, t.location, b.branch_name, t.terminal_status " +
            "FROM terminals t " +
            "INNER JOIN bqr_applications a ON t.application_id = a.id " +
            "LEFT JOIN branches b ON a.branch_id = b.id " +
            "WHERE t.terminal_status = :status " +
            "ORDER BY t.id DESC", nativeQuery = true)
    List<Object[]> findNativeByStatus(@org.springframework.data.repository.query.Param("status") String status);

    @org.springframework.data.jpa.repository.Query(value = "SELECT " +
            "t.id, a.id as application_id, a.application_no, t.created_at, a.merchant_name, a.owner_name, t.terminal_name, t.location, b.branch_name, t.terminal_status " +
            "FROM terminals t " +
            "INNER JOIN bqr_applications a ON t.application_id = a.id " +
            "LEFT JOIN branches b ON a.branch_id = b.id " +
            "WHERE t.terminal_status IN :statuses " +
            "ORDER BY t.id DESC", nativeQuery = true)
    List<Object[]> findNativeByStatusIn(@org.springframework.data.repository.query.Param("statuses") java.util.Collection<String> statuses);
}
