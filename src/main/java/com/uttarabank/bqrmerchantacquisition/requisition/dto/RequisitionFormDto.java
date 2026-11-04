package com.uttarabank.bqrmerchantacquisition.requisition.dto;

import com.uttarabank.bqrmerchantacquisition.domain.requisition.RequisitionStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RequisitionFormDto {

    private Long id;

    private String requisitionNo;

    private Long branchId;

    private Long applicationId;

    private Long terminalId;

    @NotBlank(message = "Merchant name is required")
    @Size(max = 200, message = "Merchant name cannot exceed 200 characters")
    private String merchantName;

    @NotBlank(message = "Item type is required")
    private String itemType;

    @NotNull(message = "Quantity requested is required")
    @Min(value = 1, message = "Quantity requested must be at least 1")
    private Integer quantityRequested;

    private Integer quantityApproved;

    private RequisitionStatus status;

    @Size(max = 500, message = "Remarks cannot exceed 500 characters")
    private String remarks;
}

