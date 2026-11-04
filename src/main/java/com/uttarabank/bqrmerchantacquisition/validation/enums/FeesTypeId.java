package com.uttarabank.bqrmerchantacquisition.validation.enums;

import lombok.Getter;

/**
 * T_FEES_TYPE_ID: only 1 (Percentage), 2 (Flat), or 3 (Tiered)
 */
@Getter
public enum FeesTypeId {
    PERCENTAGE(1, "Percentage Fee"),
    FLAT(2, "Flat Fee"),
    TIERED(3, "Tiered Fee");

    private final int code;
    private final String description;

    FeesTypeId(int code, String description) {
        this.code = code;
        this.description = description;
    }

    public static boolean isValid(Integer code) {
        if (code == null) return false;
        for (FeesTypeId type : values()) {
            if (type.code == code) return true;
        }
        return false;
    }
}
