package com.uttarabank.bqrmerchantacquisition.audit.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditMetricsDTO {
    private long totalEvents;
    private long todayEvents;
    private long securityAndAdminEvents;
    private long activeUsersToday;

    // Dashboard cards have a fixed width, so raw counts (e.g. audit_logs' total, expected to
    // reach into the millions over the required 3-year retention window) need to be abbreviated
    // to keep fitting: 5000 -> "5k", 5100 -> "5.1k", 100000 -> "100k", 1000000 -> "1m".
    public String getTotalEventsFormatted() {
        return formatCompact(totalEvents);
    }

    public String getTodayEventsFormatted() {
        return formatCompact(todayEvents);
    }

    public String getSecurityAndAdminEventsFormatted() {
        return formatCompact(securityAndAdminEvents);
    }

    public String getActiveUsersTodayFormatted() {
        return formatCompact(activeUsersToday);
    }

    private static String formatCompact(long value) {
        if (value < 1000) {
            return String.valueOf(value);
        }
        // Round first, then pick the suffix off the rounded value - otherwise a value like
        // 999,999 rounds to "1000.0k" instead of correctly bumping up to "1m".
        double roundedMillions = roundToOneDecimal(value / 1_000_000.0);
        if (roundedMillions >= 1.0) {
            return trimTrailingZero(roundedMillions) + "m";
        }
        return trimTrailingZero(roundToOneDecimal(value / 1000.0)) + "k";
    }

    private static double roundToOneDecimal(double value) {
        return Math.round(value * 10.0) / 10.0;
    }

    private static String trimTrailingZero(double value) {
        String formatted = String.format("%.1f", value);
        return formatted.endsWith(".0") ? formatted.substring(0, formatted.length() - 2) : formatted;
    }
}
