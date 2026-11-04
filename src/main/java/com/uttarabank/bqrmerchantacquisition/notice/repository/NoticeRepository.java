package com.uttarabank.bqrmerchantacquisition.notice.repository;

import com.uttarabank.bqrmerchantacquisition.notice.domain.Notice;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NoticeRepository extends JpaRepository<Notice, Long> {

    @Query("SELECT n FROM Notice n JOIN FETCH n.createdBy u LEFT JOIN FETCH u.role " +
           "WHERE n.active = true " +
           "ORDER BY n.pinned DESC, n.publishedAt DESC")
    List<Notice> findAllActiveForDisplay();

    @Query("SELECT n FROM Notice n JOIN FETCH n.createdBy u LEFT JOIN FETCH u.role " +
           "ORDER BY n.pinned DESC, n.publishedAt DESC")
    List<Notice> findAllWithCreator();

    @Query("SELECT n FROM Notice n JOIN FETCH n.createdBy u LEFT JOIN FETCH u.role WHERE n.id = :id")
    Optional<Notice> findByIdWithCreator(@Param("id") Long id);

    @Query(value = "SELECT n FROM Notice n JOIN FETCH n.createdBy u LEFT JOIN FETCH u.role " +
                   "WHERE n.active = true AND (" +
                   "LOWER(n.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
                   "LOWER(n.content) LIKE LOWER(CONCAT('%', :keyword, '%')))",
           countQuery = "SELECT COUNT(n) FROM Notice n WHERE n.active = true AND (" +
                        "LOWER(n.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
                        "LOWER(n.content) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Notice> searchActiveNotices(@Param("keyword") String keyword, Pageable pageable);

    @Query(value = "SELECT n FROM Notice n JOIN FETCH n.createdBy u LEFT JOIN FETCH u.role " +
                   "WHERE LOWER(n.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
                   "LOWER(n.content) LIKE LOWER(CONCAT('%', :keyword, '%'))",
           countQuery = "SELECT COUNT(n) FROM Notice n WHERE LOWER(n.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
                        "LOWER(n.content) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Notice> searchAllNoticesAdmin(@Param("keyword") String keyword, Pageable pageable);

    long countByActiveTrue();
}
