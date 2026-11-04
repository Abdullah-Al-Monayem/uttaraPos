package com.uttarabank.bqrmerchantacquisition.validation.enums;

import lombok.Getter;

/**
 * T_TYPE: only 1 (Static) or 2 (Dynamic)
 */
@Getter
public enum TerminalType {
    STATIC(1, "Static Terminal"),
    DYNAMIC(2, "Dynamic Terminal");

    private final int code;
    private final String description;

    TerminalType(int code, String description) {
        this.code = code;
        this.description = description;
    }

    public static boolean isValid(Integer code) {
        if (code == null) return false;
        for (TerminalType type : values()) {
            if (type.code == code) return true;
        }
        return false;
    }
}
