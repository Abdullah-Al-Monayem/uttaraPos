package com.uttarabank.bqrmerchantacquisition.report.repository;

import com.uttarabank.bqrmerchantacquisition.report.domain.ReportDispatchLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ReportDispatchLogRepository extends JpaRepository<ReportDispatchLog, Long> {

    @Query("SELECT MAX(d.sequenceNo) FROM ReportDispatchLog d WHERE d.dispatchYear = :dispatchYear")
    Optional<Integer> findMaxSequenceNoForYear(@Param("dispatchYear") Integer dispatchYear);
}
