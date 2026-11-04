package com.uttarabank.bqrmerchantacquisition.application.repository;

import com.uttarabank.bqrmerchantacquisition.domain.application.TerminalType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TerminalTypeRepository extends JpaRepository<TerminalType, Long> {

    Optional<TerminalType> findByMerchantTypeIgnoreCase(String merchantType);
}
