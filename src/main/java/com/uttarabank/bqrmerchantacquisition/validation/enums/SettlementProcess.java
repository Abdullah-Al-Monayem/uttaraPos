package com.uttarabank.bqrmerchantacquisition.validation.enums;

import lombok.Getter;

/**
 * T_SETTLEMENT_PROCESS: only 1 (Real-Time), 2 (Daily Batch), or 3 (Manual/Custom)
 */
@Getter
public enum SettlementProcess {
    REAL_TIME(1, "Real-Time (NPSB Instant)"),
    DAILY_BATCH(2, "Daily Batch (T+1)"),
    MANUAL(3, "Manual / Custom Settlement");

    private final int code;
    private final String description;

    SettlementProcess(int code, String description) {
        this.code = code;
        this.description = description;
    }

    public static boolean isValid(Integer code) {
        if (code == null) return false;
        for (SettlementProcess process : values()) {
            if (process.code == code) return true;
        }
        return false;
    }
}
