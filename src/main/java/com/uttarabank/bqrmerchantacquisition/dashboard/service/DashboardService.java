package com.uttarabank.bqrmerchantacquisition.dashboard.service;

import com.uttarabank.bqrmerchantacquisition.domain.user.User;

public interface DashboardService {
    String getCurrentUsername();
    String getCurrentUserRole();
    User getCurrentUser();
}
