package com.uttarabank.bqrmerchantacquisition.inventory.dto;

import com.uttarabank.bqrmerchantacquisition.domain.inventory.PosMachineStatus;
import jakarta.validation.constraints.NotBlank;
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
public class PosMachineFormDto {

    private Long id;

    @NotBlank(message = "Serial number is required")
    @Size(max = 100, message = "Serial number cannot exceed 100 characters")
    private String serialNumber;

    @NotBlank(message = "Model name is required")
    @Size(max = 100, message = "Model name cannot exceed 100 characters")
    private String modelName;

    @Size(max = 100, message = "Brand cannot exceed 100 characters")
    private String brand;

    @NotBlank(message = "POS type is required")
    private String posType;

    private PosMachineStatus status;

    private Long allocatedTerminalId;

    @Size(max = 500, message = "Remarks cannot exceed 500 characters")
    private String remarks;
}

