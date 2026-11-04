package com.uttarabank.bqrmerchantacquisition.domain.location;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "divisions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Division {

    @Id
    private Long id;

    @Column(name = "division_name", nullable = false, length = 100)
    private String divisionName;

    @Column(name = "division_code", nullable = false, length = 20)
    private String divisionCode;
}
