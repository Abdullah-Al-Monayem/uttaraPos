package com.uttarabank.bqrmerchantacquisition.application.repository;

import com.uttarabank.bqrmerchantacquisition.domain.application.PaymentMode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PaymentModeRepository extends JpaRepository<PaymentMode, Integer> {

    Optional<PaymentMode> findByPaymentModeIgnoreCase(String paymentMode);
}
