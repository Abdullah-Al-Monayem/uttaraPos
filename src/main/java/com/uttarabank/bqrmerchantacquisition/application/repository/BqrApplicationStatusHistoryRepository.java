package com.uttarabank.bqrmerchantacquisition.application.repository;

import com.uttarabank.bqrmerchantacquisition.domain.application.BqrApplicationStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface BqrApplicationStatusHistoryRepository extends JpaRepository<BqrApplicationStatusHistory, Long> {
    List<BqrApplicationStatusHistory> findByApplicationIdOrderByChangedAtDesc(Long applicationId);

    BqrApplicationStatusHistory findFirstByApplicationIdAndActionOrderByChangedAtDesc(Long applicationId, String action);

    @Query("SELECT h.application.branch.id, COUNT(DISTINCT h.application.id) FROM BqrApplicationStatusHistory h " +
            "WHERE h.toStatus = :toStatus AND h.changedAt >= :start AND h.changedAt < :end " +
            "GROUP BY h.application.branch.id")
    List<Object[]> countDistinctApplicationsByToStatusInPeriodGroupedByBranch(
            @Param("toStatus") String toStatus, @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("SELECT h.changedBy.id, COUNT(DISTINCT h.application.id) FROM BqrApplicationStatusHistory h " +
            "WHERE h.action = :action AND h.changedBy IS NOT NULL GROUP BY h.changedBy.id")
    List<Object[]> countDistinctApplicationsByActionGroupedByUser(@Param("action") String action);

    @Query("SELECT h.changedBy.id, COUNT(DISTINCT h.application.id) FROM BqrApplicationStatusHistory h " +
            "WHERE h.action = :action AND h.changedAt >= :start AND h.changedAt < :end AND h.changedBy IS NOT NULL " +
            "GROUP BY h.changedBy.id")
    List<Object[]> countDistinctApplicationsByActionInPeriodGroupedByUser(
            @Param("action") String action, @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}
