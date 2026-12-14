package com.uttarabank.bqrmerchantacquisition.inventory.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PosMachineBulkPreviewResponseDto {
    private boolean success;
    private String message;
    private int totalRows;
    private int newCount;
    private int existingCount;
    private int existingChangedCount;
    private int existingIdenticalCount;
    private int invalidCount;
    private List<PosMachineBulkItemDto> items;
}
