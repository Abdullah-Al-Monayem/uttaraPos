package com.uttarabank.bqrmerchantacquisition.validation.enums;

import lombok.Getter;

/**
 * T_PAYMENT_MODE: only 1 (Offline / Physical) or 2 (Online / Web)
 */
@Getter
public enum PaymentMode {
    OFFLINE(1, "Offline / In-Store"),
    ONLINE(2, "Online / E-Commerce");

    private final int code;
    private final String description;

    PaymentMode(int code, String description) {
        this.code = code;
        this.description = description;
    }

    public static boolean isValid(Integer code) {
        if (code == null) return false;
        for (PaymentMode mode : values()) {
            if (mode.code == code) return true;
        }
        return false;
    }
}
