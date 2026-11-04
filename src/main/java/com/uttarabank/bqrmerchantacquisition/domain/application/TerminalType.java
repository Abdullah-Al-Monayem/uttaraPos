package com.uttarabank.bqrmerchantacquisition.domain.application;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "terminal_types")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TerminalType {

    @Id
    private Long id;

    @Column(name = "merchant_type", nullable = false, length = 255)
    private String merchantType;
}
