package com.uttarabank.bqrmerchantacquisition.domain.user;

import com.uttarabank.bqrmerchantacquisition.domain.branch.Branch;
import com.uttarabank.bqrmerchantacquisition.domain.role.Role;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "employee_id", nullable = false, unique = true, length = 100)
    private String employeeId;

    public String getUsername() {
        return employeeId;
    }

    public void setUsername(String username) {
        this.employeeId = username;
    }

    @Column(nullable = false)
    private String password;

    @Column(name = "full_name", nullable = false, length = 150)
    private String fullName;

    @Column(nullable = false)
    @Builder.Default
    private boolean enabled = true;

    @Column(name = "password_change_required", nullable = false)
    @Builder.Default
    private boolean passwordChangeRequired = false;

    @Column(name = "failed_login_attempts", nullable = false)
    @Builder.Default
    private int failedLoginAttempts = 0;

    @Column(name = "account_locked_until")
    private java.time.LocalDateTime accountLockedUntil;

    public boolean isAccountLocked() {
        if (accountLockedUntil == null) {
            return false;
        }
        return accountLockedUntil.isAfter(java.time.LocalDateTime.now());
    }

    public void lockAccount(int durationMinutes) {
        this.accountLockedUntil = java.time.LocalDateTime.now().plusMinutes(durationMinutes);
    }

    public void unlockAccount() {
        this.accountLockedUntil = null;
        this.failedLoginAttempts = 0;
    }

    public void incrementFailedAttempts() {
        this.failedLoginAttempts++;
    }

    public void resetFailedAttempts() {
        this.failedLoginAttempts = 0;
        this.accountLockedUntil = null;
    }

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "branch_id", nullable = true)
    private Branch branch;

    public Branch getBranch() {
        return branch;
    }

    public boolean isSuperAdmin() {
        return role != null && (role.getName().equalsIgnoreCase("SUPER_ADMIN") ||
                role.getName().equalsIgnoreCase("ROLE_SUPER_ADMIN"));
    }

    public boolean isAdmin() {
        return role != null && (role.getName().equalsIgnoreCase("ADMIN") ||
                role.getName().equalsIgnoreCase("ROLE_ADMIN") ||
                isSuperAdmin());
    }

    public boolean isPosAdmin() {
        return role != null && (role.getName().equalsIgnoreCase("POS_ADMIN") ||
                role.getName().equalsIgnoreCase("ROLE_POS_ADMIN") ||
                role.getName().equalsIgnoreCase("CD_ADMIN") ||
                role.getName().equalsIgnoreCase("ROLE_CD_ADMIN"));
    }

    public boolean isCdAdmin() {
        return isPosAdmin();
    }

    public boolean isSuperMaker() {
        return false;
    }

    public boolean isSuperChecker() {
        return false;
    }

    public boolean isBranchMaker() {
        return hasPermission("APP_CREATE") || hasPermission("APP_EDIT");
    }

    public boolean isBranchChecker() {
        return (role != null && ("BRANCH_CHECKER".equalsIgnoreCase(role.getName())
                || "ROLE_BRANCH_CHECKER".equalsIgnoreCase(role.getName())))
                || hasPermission("APP_CHECK");
    }

    public boolean hasPermission(String permissionCode) {
        if (isSuperAdmin()) {
            return true;
        }
        if (role == null || role.getPermissions() == null || permissionCode == null) {
            return false;
        }
        return role.getPermissions().stream()
                .anyMatch(p -> p.getCode() != null && p.getCode().equalsIgnoreCase(permissionCode.trim()));
    }

    public boolean isHeadOfficeUser() {
        return branch == null || branch.isHeadOffice();
    }

    public boolean hasAllBranchViewPermission() {
        return isSuperAdmin() || isSuperMaker() || isSuperChecker() || hasPermission("APP_ALL_BRANCH_VIEW") || hasPermission("ALL_BRANCH_VIEW") || hasPermission("APP_BRANCH_SELECT");
    }

    public boolean hasCentralOperationalPermission() {
        if (isSuperAdmin()) {
            return true;
        }
        return hasPermission("APP_APPROVE") ||
               hasPermission("ITCL_EXPORT") ||
               hasPermission("QR_UPLOAD") ||
               hasPermission("REPORT_EXPORT") ||
               hasPermission("CONFIG_VIEW") ||
               hasPermission("CONFIG_EDIT") ||
               hasPermission("INVENTORY_MANAGE") ||
               hasPermission("TERMINAL_MANAGE") ||
               hasPermission("POS_ACTIVATE") ||
               hasPermission("REQUISITION_APPROVE");
    }

    public boolean canSelectAcquiringBranch() {
        return isSuperAdmin() || isSuperMaker() || isSuperChecker() || hasPermission("BRANCH_SELECT") || hasPermission("APP_BRANCH_SELECT");
    }

    /**
     * Determines whether this user is restricted to viewing/managing only their own assigned branch.
     * Central / Head Office users have bank-wide visibility.
     * Any user attached to a physical bank branch (Branch Maker, Branch Checker, Manager, Second Officer)
     * is strictly restricted to their assigned branch's applications.
     */
    public boolean isBranchScoped() {
        if (isSuperAdmin() || isSuperMaker() || isSuperChecker() || hasAllBranchViewPermission() || isHeadOfficeUser()) {
            return false;
        }
        return branch != null && !branch.isHeadOffice();
    }
}
