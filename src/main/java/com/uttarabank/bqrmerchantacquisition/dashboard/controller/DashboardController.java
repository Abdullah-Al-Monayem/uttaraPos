package com.uttarabank.bqrmerchantacquisition.dashboard.controller;

import com.uttarabank.bqrmerchantacquisition.application.dto.ApplicationResponseDto;
import com.uttarabank.bqrmerchantacquisition.application.service.ApplicationService;
import com.uttarabank.bqrmerchantacquisition.audit.domain.AuditLog;
import com.uttarabank.bqrmerchantacquisition.audit.service.AuditService;
import com.uttarabank.bqrmerchantacquisition.authentication.repository.RoleRepository;
import com.uttarabank.bqrmerchantacquisition.authentication.repository.UserRepository;
import com.uttarabank.bqrmerchantacquisition.branch.repository.BranchRepository;
import com.uttarabank.bqrmerchantacquisition.dashboard.service.DashboardService;
import com.uttarabank.bqrmerchantacquisition.domain.user.User;
import com.uttarabank.bqrmerchantacquisition.notice.dto.NoticeResponseDto;
import com.uttarabank.bqrmerchantacquisition.notice.service.NoticeService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;
    private final BranchRepository branchRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final ApplicationService applicationService;
    private final AuditService auditService;
    private final NoticeService noticeService;

    public DashboardController(DashboardService dashboardService,
                               BranchRepository branchRepository,
                               UserRepository userRepository,
                               RoleRepository roleRepository,
                               ApplicationService applicationService,
                               AuditService auditService,
                               NoticeService noticeService) {
        this.dashboardService = dashboardService;
        this.branchRepository = branchRepository;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.applicationService = applicationService;
        this.auditService = auditService;
        this.noticeService = noticeService;
    }

    @GetMapping
    public String getDashboard(Model model) {
        User currentUser = dashboardService.getCurrentUser();
        String username = dashboardService.getCurrentUsername();
        String role = dashboardService.getCurrentUserRole();

        boolean isSuperAdmin = currentUser != null && currentUser.isAdmin();
        boolean isCdAdmin = currentUser != null && !isSuperAdmin && (currentUser.isCdAdmin() || currentUser.hasCentralOperationalPermission() || currentUser.canSelectAcquiringBranch());
        boolean isBranchUser = currentUser != null && !isSuperAdmin && !isCdAdmin && currentUser.isBranchScoped();

        model.addAttribute("username", username);
        model.addAttribute("role", role);
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("isBranchUser", isBranchUser);
        model.addAttribute("isSuperAdmin", isSuperAdmin);
        model.addAttribute("isCdAdmin", isCdAdmin);

        // BQR Application Statistics & Recent Applications (Scope-Aware)
        Map<String, Long> stats = java.util.Collections.emptyMap();
        try {
            stats = applicationService.getStatistics(currentUser);
        } catch (Exception ignored) {
            stats = new java.util.HashMap<>();
        }
        model.addAttribute("stats", stats);

        List<ApplicationResponseDto> recentApplications = java.util.Collections.emptyList();
        try {
            recentApplications = applicationService.getRecentApplications(currentUser, 8);
        } catch (Exception ignored) {}
        model.addAttribute("recentApplications", recentApplications);

        // System Admin & Security Metrics
        long totalBranches = 0;
        long totalUsers = 0;
        long totalRoles = 0;
        try {
            totalBranches = branchRepository.count();
            totalUsers = userRepository.count();
            totalRoles = roleRepository.count();
        } catch (Exception ignored) {}
        model.addAttribute("totalBranches", totalBranches);
        model.addAttribute("totalUsers", totalUsers);
        model.addAttribute("totalRoles", totalRoles);

        List<User> recentUsers = java.util.Collections.emptyList();
        try {
            recentUsers = userRepository.findTop5ByOrderByIdDesc();
        } catch (Exception ignored) {}
        model.addAttribute("recentUsers", recentUsers);

        List<AuditLog> recentAuditLogs = java.util.Collections.emptyList();
        try {
            recentAuditLogs = auditService.getRecentLogs().stream()
                    .limit(6)
                    .collect(Collectors.toList());
        } catch (Exception ignored) {}
        model.addAttribute("recentAuditLogs", recentAuditLogs);

        // Active Notices for Notice Board
        List<NoticeResponseDto> activeNotices = java.util.Collections.emptyList();
        long totalActiveNotices = 0;
        try {
            activeNotices = noticeService.getActiveNoticesForDisplay(5);
            totalActiveNotices = noticeService.countActiveNotices();
        } catch (Exception ignored) {}
        model.addAttribute("activeNotices", activeNotices);
        model.addAttribute("totalActiveNotices", totalActiveNotices);

        model.addAttribute("activeMenu", "dashboard");
        return "dashboard/index";
    }
}
