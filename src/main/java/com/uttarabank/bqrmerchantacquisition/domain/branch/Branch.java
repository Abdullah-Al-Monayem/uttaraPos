package com.uttarabank.bqrmerchantacquisition.domain.branch;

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

@Entity
@Table(name = "branches")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Branch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "branch_code", nullable = false, unique = true, length = 50)
    private String branchCode;

    @Column(name = "branch_name", nullable = false, length = 150)
    private String branchName;

    @Column(name = "zone_id", length = 50)
    private String zoneId;

    @Column(name = "zone_name", length = 150)
    private String zoneName;

    @Column(name = "routing_number", length = 30)
    private String routingNumber;

    @Column(name = "district", length = 100)
    private String district;

    @Column(name = "address", length = 500)
    private String address;

    @Column(name = "phone", length = 50)
    private String phone;

    @Column(name = "email", length = 100)
    private String email;

    @Column(name = "status", nullable = false)
    @Builder.Default
    private boolean status = true;

    public String getBranchCode() {
        return branchCode;
    }

    public String getBranchName() {
        return branchName;
    }

    public boolean isHeadOffice() {
        return "1180".equalsIgnoreCase(branchCode) ||
               (branchName != null && branchName.toLowerCase().contains("head office"));
    }
}
