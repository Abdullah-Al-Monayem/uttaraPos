package com.uttarabank.bqrmerchantacquisition.audit.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditFilterDTO {

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startDate;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate endDate;

    private String username;
    private String action;
    private String entityName;
    private String searchTerm;

    @Builder.Default
    private int page = 0;

    @Builder.Default
    private String size = "15";

    public void setSize(int size) {
        this.size = String.valueOf(size);
    }

    public void setSize(String size) {
        this.size = size;
    }
}
