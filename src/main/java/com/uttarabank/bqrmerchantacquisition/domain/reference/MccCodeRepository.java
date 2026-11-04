package com.uttarabank.bqrmerchantacquisition.domain.reference;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MccCodeRepository extends JpaRepository<MccCode, Long> {

    List<MccCode> findAllByOrderByCodeAsc();
}
