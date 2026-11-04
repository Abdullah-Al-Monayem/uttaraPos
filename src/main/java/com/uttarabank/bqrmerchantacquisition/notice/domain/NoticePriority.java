package com.uttarabank.bqrmerchantacquisition.notice.domain;

import lombok.Getter;

@Getter
public enum NoticePriority {
    NORMAL("Normal", "bg-teal-lt text-teal", "bi-info-circle"),
    IMPORTANT("Important", "bg-warning-lt text-warning", "bi-exclamation-circle"),
    URGENT("Urgent", "bg-danger text-white", "bi-exclamation-triangle-fill");

    private final String displayName;
    private final String badgeClass;
    private final String iconClass;

    NoticePriority(String displayName, String badgeClass, String iconClass) {
        this.displayName = displayName;
        this.badgeClass = badgeClass;
        this.iconClass = iconClass;
    }
}
