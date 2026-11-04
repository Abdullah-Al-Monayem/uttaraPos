package com.uttarabank.bqrmerchantacquisition.authentication.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginAttemptResult {
    private boolean locked;
    private int lockoutMinutes;
    private int remainingAttempts;
    private boolean userExists;
    private String username;

    public static LoginAttemptResult locked(String username, int lockoutMinutes) {
        return LoginAttemptResult.builder()
                .locked(true)
                .lockoutMinutes(lockoutMinutes)
                .remainingAttempts(0)
                .userExists(true)
                .username(username)
                .build();
    }

    public static LoginAttemptResult failed(String username, int remainingAttempts) {
        return LoginAttemptResult.builder()
                .locked(false)
                .lockoutMinutes(0)
                .remainingAttempts(remainingAttempts)
                .userExists(true)
                .username(username)
                .build();
    }

    public static LoginAttemptResult unknownUser(String username) {
        return LoginAttemptResult.builder()
                .locked(false)
                .lockoutMinutes(0)
                .remainingAttempts(-1)
                .userExists(false)
                .username(username)
                .build();
    }
}
