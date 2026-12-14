package com.uttarabank.bqrmerchantacquisition.inventory.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PosMachineBulkItemDto {
    private int rowIndex;
    private String serialNumber;
    private String modelName;
    private String brand;
    private String posType;
    private String status;
    private String remarks;

    // Preview / validation status: "NEW", "EXISTS_IN_DB", "DUPLICATE_IN_FILE", "INVALID"
    private String rowStatus;
    private String message;

    // Compare & Replace tracking fields
    private String existingModelName;
    private String existingBrand;
    private String existingPosType;
    private String existingStatus;
    private String existingRemarks;
    private boolean hasChanges;
    private boolean overwrite;
}
