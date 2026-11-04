package com.uttarabank.bqrmerchantacquisition.notice.domain;

import lombok.Getter;

@Getter
public enum NoticeCategory {
    GENERAL("General Notice", "bi-megaphone"),
    INSTRUCTION("Operational Instruction", "bi-journal-check"),
    CIRCULAR("Circular / Guideline", "bi-file-earmark-ruled"),
    TECHNICAL("Technical Update", "bi-cpu"),
    MAINTENANCE("System Maintenance", "bi-tools");

    private final String displayName;
    private final String iconClass;

    NoticeCategory(String displayName, String iconClass) {
        this.displayName = displayName;
        this.iconClass = iconClass;
    }
}
