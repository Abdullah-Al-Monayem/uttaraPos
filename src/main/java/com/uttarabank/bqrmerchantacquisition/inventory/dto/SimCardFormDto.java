package com.uttarabank.bqrmerchantacquisition.inventory.dto;

import com.uttarabank.bqrmerchantacquisition.domain.inventory.SimCardStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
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
public class SimCardFormDto {

    private Long id;

    @NotBlank(message = "Mobile number is required")
    @Pattern(regexp = "^(01[3-9]\\d{8})$", message = "Must be a valid 11-digit Bangladeshi mobile number (e.g. 017XXXXXXXX)")
    private String mobileNumber;

    @NotBlank(message = "ICCID is required")
    @Size(max = 30, message = "ICCID cannot exceed 30 characters")
    private String iccid;

    @NotBlank(message = "Operator is required")
    private String operator;

    private SimCardStatus status;

    private Long allocatedPosMachineId;

    @Size(max = 500, message = "Remarks cannot exceed 500 characters")
    private String remarks;
}

