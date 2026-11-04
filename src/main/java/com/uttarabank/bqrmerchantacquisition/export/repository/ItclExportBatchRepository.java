package com.uttarabank.bqrmerchantacquisition.export.repository;

import com.uttarabank.bqrmerchantacquisition.export.domain.ItclExportBatch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ItclExportBatchRepository extends JpaRepository<ItclExportBatch, Long> {

    @Query("SELECT MAX(b.sequenceNo) FROM ItclExportBatch b WHERE b.exportDate = :exportDate")
    Optional<Integer> findMaxSequenceNoForDate(@Param("exportDate") LocalDate exportDate);

    List<ItclExportBatch> findAllByOrderByCreatedAtDesc();

    @Query("SELECT DISTINCT b FROM ItclExportBatch b LEFT JOIN FETCH b.items i LEFT JOIN FETCH i.application a LEFT JOIN FETCH i.terminal t ORDER BY b.createdAt DESC")
    List<ItclExportBatch> findAllWithItemsAndApplications();

    @Query("SELECT b FROM ItclExportBatch b LEFT JOIN FETCH b.items i LEFT JOIN FETCH i.application a LEFT JOIN FETCH i.terminal t WHERE b.id = :id")
    Optional<ItclExportBatch> findByIdWithDetails(@Param("id") Long id);

    @Query(value = "SELECT " +
                   "b.id, b.file_id, b.export_date, b.total_applications, b.total_terminals, b.created_by, b.created_at, " +
                   "(CASE " +
                   "WHEN COUNT(t.id) = 0 THEN b.status " +
                   "WHEN SUM(CASE WHEN t.terminal_status = 'QR_CODE_DOWNLOADED' THEN 1 ELSE 0 END) = COUNT(t.id) THEN 'Delivered' " +
                   "WHEN SUM(CASE WHEN t.terminal_status IN ('QR_CODE_UPLOADED', 'QR_CODE_DOWNLOADED') THEN 1 ELSE 0 END) = COUNT(t.id) THEN 'QR Uploaded' " +
                   "WHEN SUM(CASE WHEN t.terminal_status IN ('QR_CODE_UPLOADED', 'QR_CODE_DOWNLOADED') THEN 1 ELSE 0 END) > 0 THEN 'Partially Uploaded' " +
                   "ELSE b.status END) AS derivedStatusDisplayName " +
                   "FROM itcl_export_batches b " +
                   "LEFT JOIN itcl_export_batch_items i ON b.id = i.batch_id " +
                   "LEFT JOIN terminals t ON i.application_id = t.application_id " +
                   "GROUP BY b.id, b.file_id, b.export_date, b.total_applications, b.total_terminals, b.created_by, b.created_at, b.status " +
                   "ORDER BY b.created_at DESC", 
           nativeQuery = true)
    List<Object[]> findAllBatchSummariesNative();

    Optional<ItclExportBatch> findByFileId(String fileId);
}
