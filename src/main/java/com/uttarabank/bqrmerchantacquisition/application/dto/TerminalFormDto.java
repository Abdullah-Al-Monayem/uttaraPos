package com.uttarabank.bqrmerchantacquisition.application.dto;

import com.uttarabank.bqrmerchantacquisition.validation.annotation.BdMobileNumber;
import com.uttarabank.bqrmerchantacquisition.validation.annotation.MccCode;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TerminalFormDto {

    private Long id;

    @NotBlank(message = "Terminal Name is required")
    private String terminalName;

    @NotBlank(message = "Location is required")
    private String location;

    @NotBlank(message = "Terminal Mobile No. is required")
    @BdMobileNumber
    private String terminalMobileNo;

    @NotBlank(message = "MCC is required")
    @MccCode
    private String mcc;
}
