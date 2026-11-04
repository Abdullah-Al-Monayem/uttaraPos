package com.uttarabank.bqrmerchantacquisition.dashboard.service;

import com.uttarabank.bqrmerchantacquisition.authentication.repository.UserRepository;
import com.uttarabank.bqrmerchantacquisition.domain.user.User;
import com.uttarabank.bqrmerchantacquisition.util.SecurityUtils;
import org.springframework.stereotype.Service;

@Service
public class DashboardServiceImpl implements DashboardService {

    private final UserRepository userRepository;

    public DashboardServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public String getCurrentUsername() {
        return SecurityUtils.getCurrentUsername();
    }

    @Override
    public String getCurrentUserRole() {
        return SecurityUtils.getCurrentUserRole();
    }

    @Override
    public User getCurrentUser() {
        String username = getCurrentUsername();
        if (username != null && !username.isBlank() && !"SYSTEM".equals(username) && !"anonymousUser".equals(username)) {
            return userRepository.findByUsername(username)
                    .orElseGet(() -> SecurityUtils.getCurrentUser().orElse(null));
        }
        return SecurityUtils.getCurrentUser().orElse(null);
    }
}
