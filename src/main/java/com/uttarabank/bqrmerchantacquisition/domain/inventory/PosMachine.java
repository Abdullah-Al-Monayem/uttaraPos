package com.uttarabank.bqrmerchantacquisition.domain.inventory;

import com.uttarabank.bqrmerchantacquisition.domain.application.Terminal;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "pos_machines")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PosMachine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "serial_number", nullable = false, unique = true, length = 100)
    private String serialNumber;

    @Column(name = "model_name", nullable = false, length = 100)
    private String modelName;

    @Column(name = "brand", length = 100)
    private String brand;

    @Column(name = "pos_type", nullable = false, length = 50)
    @Builder.Default
    private String posType = "ANDROID_POS";

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    @Builder.Default
    private PosMachineStatus status = PosMachineStatus.IN_STOCK;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "allocated_terminal_id")
    private Terminal allocatedTerminal;

    @OneToOne(mappedBy = "allocatedPosMachine", fetch = FetchType.LAZY)
    private SimCard allocatedSimCard;

    @Column(name = "remarks", length = 500)
    private String remarks;

    @Column(name = "created_by", nullable = false, length = 50)
    @Builder.Default
    private String createdBy = "SYSTEM";

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_by", length = 50)
    private String updatedBy;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }
}

