package com.uttarabank.bqrmerchantacquisition.export.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "bqr_itcl_form_overrides")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ItclFormOverride {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "application_id", nullable = false, unique = true)
    private Long applicationId;

    // Terminal Information: Sl. No 1 to 6
    @Column(name = "mid", length = 50)
    private String mid;

    @Column(name = "tid", length = 100)
    private String tid;

    @Column(name = "number_of_terminals")
    private Integer numberOfTerminals;

    @Column(name = "mcc_code", length = 50)
    private String mccCode;

    @Column(name = "mdr_percent", length = 20)
    private String mdrPercent;

    @Column(name = "terminal_type_bdt")
    private Boolean terminalTypeBdt;

    @Column(name = "terminal_type_usd")
    private Boolean terminalTypeUsd;

    // Terminal Information: Sl. No 10 to 12
    @Column(name = "sim_gp")
    private Boolean simGp;

    @Column(name = "sim_blink")
    private Boolean simBlink;

    @Column(name = "sim_robi")
    private Boolean simRobi;

    @Column(name = "sim_airtel")
    private Boolean simAirtel;

    @Column(name = "sim_teletalk")
    private Boolean simTeletalk;

    @Column(name = "terminal_brand", length = 100)
    private String terminalBrand;

    @Column(name = "terminal_serial_no", length = 255)
    private String terminalSerialNo;

    // Page 2: Sections 3 to 6
    @Column(name = "network_onus")
    private Boolean networkOnus;

    @Column(name = "network_qcash")
    private Boolean networkQcash;

    @Column(name = "network_visa")
    private Boolean networkVisa;

    @Column(name = "network_mc")
    private Boolean networkMc;

    @Column(name = "network_npsb")
    private Boolean networkNpsb;

    @Column(name = "cap_magnetic_stripe")
    private Boolean capMagneticStripe;

    @Column(name = "cap_chip_reader")
    private Boolean capChipReader;

    @Column(name = "cap_contactless")
    private Boolean capContactless;

    @Column(name = "pin_mandatory")
    private Boolean pinMandatory;

    @Column(name = "pin_and_without_pin")
    private Boolean pinAndWithoutPin;

    @Column(name = "deployment_date", length = 20)
    private String deploymentDate;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "updated_by", length = 100)
    private String updatedBy;
}
