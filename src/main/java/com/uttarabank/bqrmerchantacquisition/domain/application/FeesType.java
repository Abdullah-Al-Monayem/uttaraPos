package com.uttarabank.bqrmerchantacquisition.domain.application;

// Matches ITCL's T_FEES_TYPE_ID coding exactly: 1=Percentage, 2=Fix, 3=Matrix.
public enum FeesType {
    PERCENTAGE(1, "Percentage"),
    FIX(2, "Fix"),
    MATRIX(3, "Matrix");

    private final int code;
    private final String displayName;

    FeesType(int code, String displayName) {
        this.code = code;
        this.displayName = displayName;
    }

    public int getCode() {
        return code;
    }

    public String getDisplayName() {
        return displayName;
    }
}
