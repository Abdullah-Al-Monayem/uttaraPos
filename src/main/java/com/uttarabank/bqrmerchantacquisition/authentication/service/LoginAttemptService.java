package com.uttarabank.bqrmerchantacquisition.authentication.service;

import com.uttarabank.bqrmerchantacquisition.authentication.dto.BlockedIpDto;
import com.uttarabank.bqrmerchantacquisition.authentication.dto.LoginAttemptResult;

import java.util.List;

public interface LoginAttemptService {

    void processSuccessfulLogin(String username, String clientIp);

    LoginAttemptResult processFailedLogin(String username, String clientIp);

    boolean isIpBlocked(String clientIp);

    void recordIpRequest(String clientIp);

    List<BlockedIpDto> getBlockedIps();

    boolean unblockIp(String clientIp, String adminUsername);

    void unblockAllIps(String adminUsername);
}
