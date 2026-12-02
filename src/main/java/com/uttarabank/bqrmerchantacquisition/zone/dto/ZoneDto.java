package com.uttarabank.bqrmerchantacquisition.zone.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ZoneDto {
    private Long id;
    private String zoneCode;
    private String zoneName;
    private String description;
    @Builder.Default
    private Boolean status = true;
    private LocalDateTime createdAt;
    private long branchCount;
}
