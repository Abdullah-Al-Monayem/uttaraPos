package com.uttarabank.bqrmerchantacquisition.domain.application;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "t_payment_modes")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentMode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "payment_mode", nullable = false, unique = true, length = 100)
    private String paymentMode;

}
