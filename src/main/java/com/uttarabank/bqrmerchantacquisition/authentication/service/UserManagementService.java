package com.uttarabank.bqrmerchantacquisition.authentication.service;

import com.uttarabank.bqrmerchantacquisition.application.repository.ApplicationRepository;
import com.uttarabank.bqrmerchantacquisition.authentication.dto.UserBulkItemDto;
import com.uttarabank.bqrmerchantacquisition.authentication.dto.UserBulkPreviewResponseDto;
import com.uttarabank.bqrmerchantacquisition.authentication.dto.UserFormDto;
import com.uttarabank.bqrmerchantacquisition.authentication.dto.UserResponseDto;
import com.uttarabank.bqrmerchantacquisition.authentication.repository.RoleRepository;
import com.uttarabank.bqrmerchantacquisition.authentication.repository.UserRepository;
import com.uttarabank.bqrmerchantacquisition.branch.repository.BranchRepository;
import com.uttarabank.bqrmerchantacquisition.domain.branch.Branch;
import com.uttarabank.bqrmerchantacquisition.domain.role.Role;
import com.uttarabank.bqrmerchantacquisition.domain.user.User;
import com.uttarabank.bqrmerchantacquisition.exception.BusinessException;
import com.uttarabank.bqrmerchantacquisition.util.PasswordPolicyValidator;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class UserManagementService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final BranchRepository branchRepository;
    private final ApplicationRepository applicationRepository;
    private final PasswordEncoder passwordEncoder;
    private final com.uttarabank.bqrmerchantacquisition.audit.service.AuditService auditService;
    private final jakarta.persistence.EntityManager entityManager;

    public UserManagementService(UserRepository userRepository,
                                 RoleRepository roleRepository,
                                 BranchRepository branchRepository,
                                 ApplicationRepository applicationRepository,
                                 PasswordEncoder passwordEncoder,
                                 com.uttarabank.bqrmerchantacquisition.audit.service.AuditService auditService,
                                 jakarta.persistence.EntityManager entityManager) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.branchRepository = branchRepository;
        this.applicationRepository = applicationRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditService = auditService;
        this.entityManager = entityManager;
    }

    private String getCurrentActor() {
        try {
            org.springframework.security.core.Authentication auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
                return auth.getName();
            }
        } catch (Exception ignored) {}
        return "SYSTEM";
    }

    @Transactional(readOnly = true)
    public List<UserResponseDto> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public UserResponseDto getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + id));
        return mapToDto(user);
    }

    @Transactional(readOnly = true)
    public List<Role> getAllRoles() {
        return roleRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Branch> getAllBranches() {
        return branchRepository.findAll();
    }

    @Transactional
    public void createUser(UserFormDto dto) {
        String empId = dto.getEmployeeId() != null ? dto.getEmployeeId().trim() : "";
        if (empId.isBlank()) {
            throw new IllegalArgumentException("Employee ID is required.");
        }

        if (userRepository.existsByEmployeeId(empId)) {
            throw new IllegalArgumentException("Employee ID '" + empId + "' already exists.");
        }

        PasswordPolicyValidator.ValidationResult valResult = PasswordPolicyValidator.validate(dto.getPassword());
        if (!valResult.isValid()) {
            throw new IllegalArgumentException(valResult.getErrorMessage());
        }

        Role role = roleRepository.findById(dto.getRoleId())
                .orElseThrow(() -> new IllegalArgumentException("Invalid Role ID: " + dto.getRoleId()));

        Branch branch = null;
        if (dto.getBranchId() != null) {
            branch = branchRepository.findById(dto.getBranchId())
                    .orElseThrow(() -> new IllegalArgumentException("Invalid Branch ID: " + dto.getBranchId()));
        }

        User user = User.builder()
                .employeeId(empId)
                .password(passwordEncoder.encode(dto.getPassword().trim()))
                .fullName(dto.getFullName().trim())
                .enabled(dto.isEnabled())
                .passwordChangeRequired(true)
                .role(role)
                .branch(branch)
                .build();

        userRepository.save(user);

        String branchInfo = branch != null ? branch.getBranchName() : "Head Office / Central";
        auditService.log(getCurrentActor(), "USER_CREATE", "User", user.getEmployeeId(),
                "Created user account '" + user.getFullName() + "' with role '" + role.getName() + "' (Branch: " + branchInfo + ")");
    }

    public User getUserEntityByEmployeeId(String employeeId) {
        if (employeeId == null || employeeId.isBlank()) return null;
        return userRepository.findByEmployeeId(employeeId).orElse(null);
    }

    public boolean isSuperOrSystemAdmin(User user) {
        if (user == null) return false;
        if ("admin".equalsIgnoreCase(user.getEmployeeId())) return true;
        if (user.isSuperAdmin() || user.isAdmin()) return true;
        if (user.getRole() != null && user.getRole().getName() != null) {
            String rn = user.getRole().getName().trim().toUpperCase();
            return rn.equals("ADMIN") || rn.equals("ROLE_ADMIN")
                    || rn.equals("SUPER_ADMIN") || rn.equals("ROLE_SUPER_ADMIN")
                    || rn.equals("SYSTEM ADMINISTRATOR");
        }
        return false;
    }

    private boolean isSuperAdminRole(Role role) {
        if (role == null || role.getName() == null) return false;
        String rn = role.getName().trim().toUpperCase();
        return rn.equals("ADMIN") || rn.equals("ROLE_ADMIN")
                || rn.equals("SUPER_ADMIN") || rn.equals("ROLE_SUPER_ADMIN")
                || rn.equals("SYSTEM ADMINISTRATOR");
    }

    @Transactional
    public void updateUser(Long id, UserFormDto dto) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + id));

        String actorName = getCurrentActor();
        User actor = userRepository.findByEmployeeId(actorName).orElse(null);

        boolean isTargetAdmin = isSuperOrSystemAdmin(user);
        boolean isActorAdmin = isSuperOrSystemAdmin(actor);

        // Security check: Only a Super Admin / System Admin can edit or modify a Super Admin account
        if (isTargetAdmin && !isActorAdmin) {
            throw new IllegalStateException("Only a Super Admin / System Administrator can edit or modify a Super Admin account.");
        }

        Role role = roleRepository.findById(dto.getRoleId())
                .orElseThrow(() -> new IllegalArgumentException("Invalid Role ID: " + dto.getRoleId()));

        // Role demotion protection: If target is currently Super Admin, and new role is NOT Super Admin
        if (isTargetAdmin && !isSuperAdminRole(role)) {
            long otherActiveAdmins = userRepository.findAll().stream()
                    .filter(u -> u.isEnabled() && !u.getId().equals(user.getId()) && isSuperOrSystemAdmin(u))
                    .count();
            if (otherActiveAdmins < 1) {
                throw new IllegalStateException("Cannot change role: At least one active Super Admin / System Administrator is required in the system.");
            }
        }

        // Deactivation protection inside edit modal: If deactivating an active Super Admin
        if (isTargetAdmin && user.isEnabled() && !dto.isEnabled()) {
            if (actor != null && actor.getId().equals(user.getId())) {
                throw new IllegalStateException("You cannot deactivate your own Super Admin account. Only another Super Admin can modify your status.");
            }
            long otherActiveAdmins = userRepository.findAll().stream()
                    .filter(u -> u.isEnabled() && !u.getId().equals(user.getId()) && isSuperOrSystemAdmin(u))
                    .count();
            if (otherActiveAdmins < 1) {
                throw new IllegalStateException("Cannot deactivate the only active Super Admin account. At least one active Super Admin is required.");
            }
        }

        Branch branch = null;
        if (dto.getBranchId() != null) {
            branch = branchRepository.findById(dto.getBranchId())
                    .orElseThrow(() -> new IllegalArgumentException("Invalid Branch ID: " + dto.getBranchId()));
        }

        user.setFullName(dto.getFullName().trim());
        user.setRole(role);
        user.setBranch(branch);
        user.setEnabled(dto.isEnabled());

        if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
            PasswordPolicyValidator.ValidationResult passVal = PasswordPolicyValidator.validate(dto.getPassword().trim());
            if (!passVal.isValid()) {
                throw new IllegalArgumentException(passVal.getErrorMessage());
            }
            user.setPassword(passwordEncoder.encode(dto.getPassword().trim()));
            user.setPasswordChangeRequired(true);
        }

        userRepository.save(user);

        auditService.log(getCurrentActor(), "USER_UPDATE", "User", user.getEmployeeId(),
                "Updated user profile for '" + user.getFullName() + "' (Role: " + role.getName() + ")");
    }

    @Transactional
    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + id));

        String actorName = getCurrentActor();
        User actor = userRepository.findByEmployeeId(actorName).orElse(null);

        boolean isTargetAdmin = isSuperOrSystemAdmin(user);
        boolean isActorAdmin = isSuperOrSystemAdmin(actor);

        if (isTargetAdmin) {
            // Must be performed by a Super Admin
            if (!isActorAdmin) {
                throw new IllegalStateException("Only a Super Admin / System Administrator can delete a Super Admin account.");
            }
            // "Only ANOTHER super admin can do" -> Cannot delete self!
            if (actor != null && (actor.getId().equals(user.getId()) || actor.getEmployeeId().equalsIgnoreCase(user.getEmployeeId()))) {
                throw new IllegalStateException("You cannot delete your own Super Admin account. Only another Super Admin can delete this account.");
            }
            // Cannot delete if this is the last remaining active Super Admin
            long otherActiveAdmins = userRepository.findAll().stream()
                    .filter(u -> u.isEnabled() && !u.getId().equals(user.getId()) && isSuperOrSystemAdmin(u))
                    .count();
            if (otherActiveAdmins < 1) {
                throw new IllegalStateException("Cannot delete the last remaining active Super Admin account. At least one active Super Admin is required in the system.");
            }
        }

        // Safely unlink foreign key references in related tables so historical records remain intact while removing user
        Long uid = user.getId();
        entityManager.createNativeQuery("UPDATE bqr_applications SET created_by = NULL WHERE created_by = :uid")
                .setParameter("uid", uid).executeUpdate();
        entityManager.createNativeQuery("UPDATE bqr_applications SET updated_by = NULL WHERE updated_by = :uid")
                .setParameter("uid", uid).executeUpdate();
        entityManager.createNativeQuery("UPDATE bqr_application_status_history SET changed_by = NULL WHERE changed_by = :uid")
                .setParameter("uid", uid).executeUpdate();
        entityManager.createNativeQuery("UPDATE notices SET created_by_user_id = NULL WHERE created_by_user_id = :uid")
                .setParameter("uid", uid).executeUpdate();
        entityManager.createNativeQuery("UPDATE report_dispatch_log SET generated_by = NULL WHERE generated_by = :uid")
                .setParameter("uid", uid).executeUpdate();
        entityManager.createNativeQuery("UPDATE roll_paper_requisitions SET maker_user_id = NULL WHERE maker_user_id = :uid")
                .setParameter("uid", uid).executeUpdate();
        entityManager.createNativeQuery("UPDATE roll_paper_requisitions SET checker_user_id = NULL WHERE checker_user_id = :uid")
                .setParameter("uid", uid).executeUpdate();
        entityManager.createNativeQuery("UPDATE roll_paper_requisitions SET pos_admin_user_id = NULL WHERE pos_admin_user_id = :uid")
                .setParameter("uid", uid).executeUpdate();

        userRepository.delete(user);
        userRepository.flush();

        auditService.log(getCurrentActor(), "USER_DELETE", "User", user.getEmployeeId(),
                "Permanently deleted user account '" + user.getFullName() + " [" + user.getEmployeeId() + "]'");
    }

    @Transactional
    public boolean toggleUserStatus(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + id));

        String actorName = getCurrentActor();
        User actor = userRepository.findByEmployeeId(actorName).orElse(null);

        boolean isTargetAdmin = isSuperOrSystemAdmin(user);
        boolean isActorAdmin = isSuperOrSystemAdmin(actor);

        if (isTargetAdmin) {
            // Must be performed by a Super Admin
            if (!isActorAdmin) {
                throw new IllegalStateException("Only a Super Admin / System Administrator can modify Super Admin status.");
            }
            // "Only ANOTHER super admin can do" -> Cannot deactivate self!
            if (actor != null && (actor.getId().equals(user.getId()) || actor.getEmployeeId().equalsIgnoreCase(user.getEmployeeId()))) {
                throw new IllegalStateException("You cannot deactivate your own Super Admin account. Only another Super Admin can modify your status.");
            }
            // If deactivating, ensure at least one active Super Admin remains
            if (user.isEnabled()) {
                long otherActiveAdmins = userRepository.findAll().stream()
                        .filter(u -> u.isEnabled() && !u.getId().equals(user.getId()) && isSuperOrSystemAdmin(u))
                        .count();
                if (otherActiveAdmins < 1) {
                    throw new IllegalStateException("Cannot deactivate the last remaining active Super Admin account. At least one active Super Admin is required in the system.");
                }
            }
        }

        boolean newStatus = !user.isEnabled();
        user.setEnabled(newStatus);
        userRepository.save(user);

        String action = newStatus ? "USER_ACTIVATE" : "USER_DEACTIVATE";
        auditService.log(getCurrentActor(), action, "User", user.getEmployeeId(),
                "Toggled user '" + user.getFullName() + "' status to " + (newStatus ? "Active" : "Inactive"));

        return newStatus;
    }

    @Transactional
    public int bulkUpdateStatus(List<Long> userIds, boolean status) {
        if (userIds == null || userIds.isEmpty()) return 0;
        List<User> users = userRepository.findAllById(userIds);

        String actorName = getCurrentActor();
        User actor = userRepository.findByEmployeeId(actorName).orElse(null);
        boolean isActorAdmin = isSuperOrSystemAdmin(actor);

        if (!status) {
            // When deactivating:
            // 1. Actor cannot deactivate themselves
            if (actor != null) {
                users = users.stream().filter(u -> !u.getId().equals(actor.getId())).collect(Collectors.toList());
            }
            // 2. Non-super-admins cannot deactivate super admins
            if (!isActorAdmin) {
                users = users.stream().filter(u -> !isSuperOrSystemAdmin(u)).collect(Collectors.toList());
            }
            // 3. Ensure at least one active super admin remains
            Set<Long> remainingAdmins = userRepository.findAll().stream()
                    .filter(u -> u.isEnabled() && isSuperOrSystemAdmin(u))
                    .map(User::getId)
                    .collect(Collectors.toSet());

            List<User> filtered = new ArrayList<>();
            for (User u : users) {
                if (isSuperOrSystemAdmin(u)) {
                    if (remainingAdmins.size() <= 1 && remainingAdmins.contains(u.getId())) {
                        continue; // Protect last active admin
                    }
                    remainingAdmins.remove(u.getId());
                }
                filtered.add(u);
            }
            users = filtered;
        }

        users.forEach(u -> u.setEnabled(status));
        userRepository.saveAll(users);

        String action = status ? "USER_BULK_ACTIVATE" : "USER_BULK_DEACTIVATE";
        auditService.log(getCurrentActor(), action, "User", "BULK",
                "Bulk updated " + users.size() + " user accounts to " + (status ? "Active" : "Inactive"));

        return users.size();
    }

    @Transactional
    public Map<String, Object> bulkDelete(List<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return Map.of("deletedCount", 0, "skippedCount", 0, "skippedNames", List.of());
        }

        List<User> users = userRepository.findAllById(userIds);
        List<User> toDelete = new ArrayList<>();
        List<String> skippedNames = new ArrayList<>();

        String actorName = getCurrentActor();
        User actor = userRepository.findByEmployeeId(actorName).orElse(null);
        boolean isActorAdmin = isSuperOrSystemAdmin(actor);

        // Calculate current active super admin pool
        Set<Long> remainingActiveAdminIds = userRepository.findAll().stream()
                .filter(u -> u.isEnabled() && isSuperOrSystemAdmin(u))
                .map(User::getId)
                .collect(Collectors.toSet());

        for (User u : users) {
            boolean isTargetAdmin = isSuperOrSystemAdmin(u);

            if (isTargetAdmin) {
                // Must be super admin actor
                if (!isActorAdmin) {
                    skippedNames.add(u.getFullName() + " [" + u.getEmployeeId() + "] (Requires Super Admin privileges to delete)");
                    continue;
                }
                // Cannot delete self
                if (actor != null && (actor.getId().equals(u.getId()) || actor.getEmployeeId().equalsIgnoreCase(u.getEmployeeId()))) {
                    skippedNames.add(u.getFullName() + " [" + u.getEmployeeId() + "] (Cannot delete your own account; only another Super Admin can delete it)");
                    continue;
                }
                // Cannot delete if it would leave 0 active super admins
                long countAfterDelete = remainingActiveAdminIds.stream().filter(id -> !id.equals(u.getId())).count();
                if (countAfterDelete < 1) {
                    skippedNames.add(u.getFullName() + " [" + u.getEmployeeId() + "] (Cannot delete the last remaining active Super Admin)");
                    continue;
                }
                remainingActiveAdminIds.remove(u.getId());
            }

            toDelete.add(u);
        }

        int deletedCount = 0;
        for (User u : toDelete) {
            try {
                Long uid = u.getId();
                entityManager.createNativeQuery("UPDATE bqr_applications SET created_by = NULL WHERE created_by = :uid").setParameter("uid", uid).executeUpdate();
                entityManager.createNativeQuery("UPDATE bqr_applications SET updated_by = NULL WHERE updated_by = :uid").setParameter("uid", uid).executeUpdate();
                entityManager.createNativeQuery("UPDATE bqr_application_status_history SET changed_by = NULL WHERE changed_by = :uid").setParameter("uid", uid).executeUpdate();
                entityManager.createNativeQuery("UPDATE notices SET created_by_user_id = NULL WHERE created_by_user_id = :uid").setParameter("uid", uid).executeUpdate();
                entityManager.createNativeQuery("UPDATE report_dispatch_log SET generated_by = NULL WHERE generated_by = :uid").setParameter("uid", uid).executeUpdate();
                entityManager.createNativeQuery("UPDATE roll_paper_requisitions SET maker_user_id = NULL WHERE maker_user_id = :uid").setParameter("uid", uid).executeUpdate();
                entityManager.createNativeQuery("UPDATE roll_paper_requisitions SET checker_user_id = NULL WHERE checker_user_id = :uid").setParameter("uid", uid).executeUpdate();
                entityManager.createNativeQuery("UPDATE roll_paper_requisitions SET pos_admin_user_id = NULL WHERE pos_admin_user_id = :uid").setParameter("uid", uid).executeUpdate();

                userRepository.delete(u);
                userRepository.flush();

                auditService.log(getCurrentActor(), "USER_BULK_DELETE", "User", u.getEmployeeId(),
                        "Deleted user account '" + u.getFullName() + " [" + u.getEmployeeId() + "]' via bulk operation");
                deletedCount++;
            } catch (Exception e) {
                skippedNames.add(u.getFullName() + " [" + u.getEmployeeId() + "] (Database constraint: " + e.getMessage() + ")");
            }
        }

        return Map.of(
                "deletedCount", deletedCount,
                "skippedCount", skippedNames.size(),
                "skippedNames", skippedNames
        );
    }

    @Transactional
    public void changePassword(String username, String oldPassword, String newPassword) {
        User user = userRepository.findByEmployeeId(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + username));
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new IllegalArgumentException("Current password is incorrect.");
        }
        PasswordPolicyValidator.ValidationResult valResult = PasswordPolicyValidator.validate(newPassword != null ? newPassword.trim() : null);
        if (!valResult.isValid()) {
            throw new IllegalArgumentException(valResult.getErrorMessage());
        }
        if (passwordEncoder.matches(newPassword.trim(), user.getPassword())) {
            throw new IllegalArgumentException("New password cannot be the same as your current password.");
        }
        user.setPassword(passwordEncoder.encode(newPassword.trim()));
        user.setPasswordChangeRequired(false);
        userRepository.save(user);

        auditService.log(username, "PASSWORD_CHANGE", "User", username,
                "User changed account password successfully");
    }

    @Transactional
    public User forceChangePassword(String username, String currentPassword, String newPassword) {
        User user = userRepository.findByEmployeeId(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + username));
        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new IllegalArgumentException("Current initial password does not match our records.");
        }
        PasswordPolicyValidator.ValidationResult valResult = PasswordPolicyValidator.validate(newPassword != null ? newPassword.trim() : null);
        if (!valResult.isValid()) {
            throw new IllegalArgumentException(valResult.getErrorMessage());
        }
        if (passwordEncoder.matches(newPassword.trim(), user.getPassword())) {
            throw new IllegalArgumentException("New password cannot be identical to the temporary password.");
        }
        user.setPassword(passwordEncoder.encode(newPassword.trim()));
        user.setPasswordChangeRequired(false);
        User savedUser = userRepository.save(user);

        auditService.log(username, "FORCE_PASSWORD_CHANGE", "User", username,
                "User updated temporary password on first login successfully");
        return savedUser;
    }

    // ================= BULK IMPORT WORKFLOW =================

    public byte[] generateSampleTemplate() {
        try {
            ClassPathResource resource = new ClassPathResource("static/samples/Sample_User_Import.xlsx");
            if (resource.exists()) {
                try (InputStream in = resource.getInputStream()) {
                    return in.readAllBytes();
                }
            }
        } catch (Exception ignored) {
        }

        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Users");

            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.DARK_GREEN.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setAlignment(HorizontalAlignment.LEFT);

            CellStyle dataStyle = workbook.createCellStyle();
            dataStyle.setAlignment(HorizontalAlignment.LEFT);

            Row header = sheet.createRow(0);
            String[] headers = {"employee_id", "full_name", "role_name", "branch_code", "password"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = header.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            String[][] sampleData = {
                    {"10501", "Rahim Ahmed", "ROLE_BRANCH_MAKER", "0501", "123"},
                    {"10502", "Fatima Akter", "ROLE_BRANCH_CHECKER", "0501", "123"},
                    {"10010", "Zubair Hossain", "ROLE_CD_ADMIN", "0001", "123"}
            };

            for (int r = 0; r < sampleData.length; r++) {
                Row row = sheet.createRow(r + 1);
                for (int c = 0; c < sampleData[r].length; c++) {
                    Cell cell = row.createCell(c);
                    cell.setCellValue(sampleData[r][c]);
                    cell.setCellStyle(dataStyle);
                }
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
                sheet.setColumnWidth(i, Math.max(sheet.getColumnWidth(i) + 1200, 4500));
            }

            workbook.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new BusinessException("Failed to generate sample user template: " + e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public UserBulkPreviewResponseDto previewBulkImport(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("Please select a valid Excel file (.xlsx or .xls) to upload.");
        }

        String filename = file.getOriginalFilename();
        if (filename == null || (!filename.toLowerCase().endsWith(".xlsx") && !filename.toLowerCase().endsWith(".xls"))) {
            throw new BusinessException("Invalid file format. Only Excel files (.xlsx, .xls) are supported.");
        }

        List<UserBulkItemDto> items = new ArrayList<>();
        Set<String> seenEmpIdsInFile = new HashSet<>();

        // Cache roles and branches for fast lookup (support both with/without ROLE_ prefix)
        List<Role> allRoles = roleRepository.findAll();
        Map<String, Role> roleMap = buildFlexibleRoleMap(allRoles);

        List<Branch> allBranches = branchRepository.findAll();
        Map<String, Branch> branchMap = buildFlexibleBranchMap(allBranches);

        try (InputStream is = file.getInputStream();
             Workbook workbook = WorkbookFactory.create(is)) {

            Sheet sheet = workbook.getSheetAt(0);
            if (sheet == null || sheet.getLastRowNum() < 0) {
                throw new BusinessException("Uploaded Excel sheet is empty.");
            }

            // Find Header Row
            Row headerRow = null;
            int headerRowNum = -1;
            int empIdCol = -1;
            int nameCol = -1;
            int roleCol = -1;
            int branchCol = -1;
            int passCol = -1;

            for (int r = 0; r <= Math.min(sheet.getLastRowNum(), 10); r++) {
                Row row = sheet.getRow(r);
                if (row == null) continue;

                for (int c = 0; c < row.getLastCellNum(); c++) {
                    Cell cell = row.getCell(c);
                    if (cell != null) {
                        String raw = getCellValueAsString(cell).trim().toLowerCase();
                        String headerVal = raw.replaceAll("[\\s_\\.\\-]+", "");

                        if (headerVal.equals("id") || headerVal.equals("empid") || headerVal.equals("employeeid") 
                                || headerVal.contains("employeeid") || headerVal.contains("empid") || headerVal.equals("userid") 
                                || headerVal.contains("userid") || headerVal.equals("pin") || headerVal.equals("username") 
                                || headerVal.equals("officerid")
                                || (headerVal.contains("id") && !headerVal.contains("role") && !headerVal.contains("branch") && !headerVal.contains("valid"))) {
                            empIdCol = c;
                        } else if (headerVal.contains("role") || headerVal.contains("userrole") || headerVal.contains("rolename") || headerVal.contains("designation")) {
                            roleCol = c;
                        } else if (headerVal.contains("fullname") || headerVal.contains("officername") || headerVal.contains("employeename")
                                || (headerVal.contains("name") && !headerVal.contains("role") && !headerVal.contains("branch") && !headerVal.contains("user"))) {
                            nameCol = c;
                        } else if (headerVal.contains("branch") || headerVal.contains("branchcode") || headerVal.contains("brcode") || headerVal.contains("outlet")) {
                            branchCol = c;
                        } else if (headerVal.contains("pass") || headerVal.contains("password") || headerVal.equals("pwd")) {
                            passCol = c;
                        }
                    }
                }

                if (empIdCol != -1 && nameCol != -1) {
                    headerRow = row;
                    headerRowNum = r;
                    break;
                } else {
                    empIdCol = -1;
                    nameCol = -1;
                    roleCol = -1;
                    branchCol = -1;
                    passCol = -1;
                }
            }

            if (headerRow == null) {
                throw new BusinessException(
                        "Invalid file structure! The uploaded file does not contain valid User headers. " +
                        "Please download the official 'Sample User Import' template and ensure columns 'employee_id' and 'full_name' are present."
                );
            }

            // Parse data rows
            for (int r = headerRowNum + 1; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null || isRowEmpty(row)) continue;

                String empId = empIdCol != -1 ? getCellValueAsString(row.getCell(empIdCol)).trim() : "";
                String fullName = nameCol != -1 ? getCellValueAsString(row.getCell(nameCol)).trim() : "";
                String roleName = roleCol != -1 ? getCellValueAsString(row.getCell(roleCol)).trim() : "";
                String branchCode = branchCol != -1 ? getCellValueAsString(row.getCell(branchCol)).trim() : "";
                String password = passCol != -1 ? getCellValueAsString(row.getCell(passCol)).trim() : "123";

                if (empId.isEmpty() && fullName.isEmpty()) continue;

                UserBulkItemDto item = UserBulkItemDto.builder()
                        .rowIndex(r + 1)
                        .employeeId(empId)
                        .fullName(fullName)
                        .roleName(roleName)
                        .branchCode(branchCode)
                        .password(password)
                        .build();

                // Validation
                if (empId.isEmpty()) {
                    item.setStatus("INVALID");
                    item.setMessage("Employee ID is required");
                    items.add(item);
                    continue;
                }

                if (fullName.isEmpty()) {
                    item.setStatus("INVALID");
                    item.setMessage("Full Name is required");
                    items.add(item);
                    continue;
                }

                // Check Role
                Role resolvedRole = null;
                if (!roleName.isEmpty()) {
                    resolvedRole = roleMap.get(roleName.toUpperCase().trim());
                    if (resolvedRole == null) {
                        resolvedRole = roleMap.get(roleName.toUpperCase().replaceAll("[\\s_\\.\\-]+", ""));
                    }
                } else {
                    resolvedRole = roleMap.get("ROLE_BRANCH_MAKER");
                    if (resolvedRole == null) resolvedRole = roleMap.get("BRANCH_MAKER");
                }

                if (resolvedRole == null) {
                    item.setStatus("INVALID");
                    item.setMessage("Role '" + roleName + "' is invalid or does not exist");
                    items.add(item);
                    continue;
                }
                item.setRoleName(resolvedRole.getName());

                // Check Branch
                Branch resolvedBranch = null;
                if (!branchCode.isEmpty()) {
                    resolvedBranch = branchMap.get(branchCode.trim());
                    if (resolvedBranch == null) {
                        resolvedBranch = branchMap.get(branchCode.toUpperCase().replaceAll("[\\s_\\.\\-]+", ""));
                    }
                    if (resolvedBranch == null) {
                        item.setStatus("INVALID");
                        item.setMessage("Branch '" + branchCode + "' not found in branches database");
                        items.add(item);
                        continue;
                    }
                } else if (resolvedRole.getName().contains("MAKER") || resolvedRole.getName().contains("CHECKER")) {
                    item.setStatus("INVALID");
                    item.setMessage("Branch Code is required for branch maker/checker roles");
                    items.add(item);
                    continue;
                }

                // Check duplicate in file
                if (!seenEmpIdsInFile.add(empId.toLowerCase())) {
                    item.setStatus("DUPLICATE_IN_FILE");
                    item.setMessage("Duplicate Employee ID in this uploaded file");
                    items.add(item);
                    continue;
                }

                // Check DB
                Optional<User> existingOpt = userRepository.findByEmployeeId(empId);
                if (existingOpt.isPresent()) {
                    User existing = existingOpt.get();
                    item.setStatus("EXISTS_IN_DB");
                    item.setExistingFullName(existing.getFullName());
                    item.setExistingRoleName(existing.getRole() != null ? existing.getRole().getName() : "N/A");
                    item.setExistingBranchCode(existing.getBranch() != null ? existing.getBranch().getBranchCode() : "");

                    boolean nameDiff = !fullName.equalsIgnoreCase(existing.getFullName());
                    boolean roleDiff = existing.getRole() == null || !resolvedRole.getId().equals(existing.getRole().getId());
                    String existingBrCode = existing.getBranch() != null ? existing.getBranch().getBranchCode() : "";
                    String newBrCode = resolvedBranch != null ? resolvedBranch.getBranchCode() : "";
                    boolean branchDiff = !existingBrCode.equalsIgnoreCase(newBrCode);

                    if (nameDiff || roleDiff || branchDiff) {
                        item.setHasChanges(true);
                        List<String> diffs = new ArrayList<>();
                        if (nameDiff) diffs.add("Name differs");
                        if (roleDiff) diffs.add("Role differs");
                        if (branchDiff) diffs.add("Branch differs");
                        item.setMessage("Already exists with differences: " + String.join(", ", diffs));
                    } else {
                        item.setHasChanges(false);
                        item.setMessage("Already exists in database with identical information");
                    }
                } else {
                    item.setStatus("NEW");
                    item.setMessage("Ready to import as new system user");
                }

                items.add(item);
            }

        } catch (BusinessException be) {
            throw be;
        } catch (Exception e) {
            throw new BusinessException("Error processing Excel file: " + e.getMessage());
        }

        if (items.isEmpty()) {
            throw new BusinessException("No valid user data rows found in the uploaded file.");
        }

        int newCount = (int) items.stream().filter(i -> "NEW".equals(i.getStatus())).count();
        int existingCount = (int) items.stream().filter(i -> "EXISTS_IN_DB".equals(i.getStatus())).count();
        int existingChangedCount = (int) items.stream().filter(i -> "EXISTS_IN_DB".equals(i.getStatus()) && i.isHasChanges()).count();
        int existingIdenticalCount = (int) items.stream().filter(i -> "EXISTS_IN_DB".equals(i.getStatus()) && !i.isHasChanges()).count();
        int invalidCount = (int) items.stream().filter(i -> "INVALID".equals(i.getStatus()) || "DUPLICATE_IN_FILE".equals(i.getStatus())).count();

        return UserBulkPreviewResponseDto.builder()
                .success(true)
                .message("File validated successfully")
                .totalRows(items.size())
                .newCount(newCount)
                .existingCount(existingCount)
                .existingChangedCount(existingChangedCount)
                .existingIdenticalCount(existingIdenticalCount)
                .invalidCount(invalidCount)
                .items(items)
                .build();
    }

    private Map<String, Role> buildFlexibleRoleMap(List<Role> allRoles) {
        Map<String, Role> roleMap = new HashMap<>();
        for (Role r : allRoles) {
            String cleanName = r.getName().toUpperCase().trim();
            String norm = cleanName.replaceAll("[\\s_\\.\\-]+", "");

            roleMap.put(cleanName, r);
            roleMap.put(norm, r);

            if (cleanName.startsWith("ROLE_")) {
                String without = cleanName.substring(5);
                roleMap.put(without, r);
                roleMap.put(without.replaceAll("[\\s_\\.\\-]+", ""), r);
            } else {
                String withRole = "ROLE_" + cleanName;
                roleMap.put(withRole, r);
                roleMap.put(withRole.replaceAll("[\\s_\\.\\-]+", ""), r);
            }

            roleMap.put(cleanName.replace("_", " "), r);
            roleMap.put(cleanName.replace("ROLE_", "").replace("_", " "), r);
        }
        return roleMap;
    }

    private Map<String, Branch> buildFlexibleBranchMap(List<Branch> allBranches) {
        Map<String, Branch> branchMap = new HashMap<>();
        for (Branch b : allBranches) {
            if (b.getBranchCode() != null && !b.getBranchCode().isBlank()) {
                String code = b.getBranchCode().trim();
                branchMap.put(code, b);
                branchMap.put(code.replaceAll("[\\s_\\.\\-]+", ""), b);
                try {
                    int num = Integer.parseInt(code);
                    branchMap.put(String.format("%04d", num), b);
                    branchMap.put(String.valueOf(num), b);
                } catch (Exception ignored) {}
            }
            if (b.getBranchName() != null && !b.getBranchName().isBlank()) {
                String bName = b.getBranchName().toUpperCase().trim();
                branchMap.put(bName, b);
                branchMap.put(bName.replaceAll("[\\s_\\.\\-]+", ""), b);
            }
        }
        return branchMap;
    }

    @Transactional
    public Map<String, Object> confirmBulkImport(List<UserBulkItemDto> items, boolean overwriteExisting) {
        if (items == null || items.isEmpty()) {
            throw new BusinessException("No user items provided for import.");
        }

        List<Role> allRoles = roleRepository.findAll();
        Map<String, Role> roleMap = buildFlexibleRoleMap(allRoles);

        List<Branch> allBranches = branchRepository.findAll();
        Map<String, Branch> branchMap = buildFlexibleBranchMap(allBranches);

        int importedCount = 0;
        int updatedCount = 0;

        for (UserBulkItemDto item : items) {
            String empId = item.getEmployeeId() != null ? item.getEmployeeId().trim() : "";
            String name = item.getFullName() != null ? item.getFullName().trim() : "";
            String roleName = item.getRoleName() != null ? item.getRoleName().trim() : "";
            String branchCode = item.getBranchCode() != null ? item.getBranchCode().trim() : "";
            String password = item.getPassword() != null && !item.getPassword().isBlank() ? item.getPassword().trim() : "123";

            if (empId.isBlank() || name.isBlank()) continue;

            Role role = roleMap.get(roleName.toUpperCase().trim());
            if (role == null) {
                role = roleMap.get(roleName.toUpperCase().replaceAll("[\\s_\\.\\-]+", ""));
            }
            if (role == null) {
                role = roleMap.get("ROLE_BRANCH_MAKER");
                if (role == null) role = roleMap.get("BRANCH_MAKER");
            }
            if (role == null) continue;

            Branch branch = null;
            if (!branchCode.isEmpty()) {
                branch = branchMap.get(branchCode.trim());
                if (branch == null) {
                    branch = branchMap.get(branchCode.toUpperCase().replaceAll("[\\s_\\.\\-]+", ""));
                }
            }

            Optional<User> existingOpt = userRepository.findByEmployeeId(empId);

            if (existingOpt.isEmpty()) {
                // New User
                User user = User.builder()
                        .employeeId(empId)
                        .password(passwordEncoder.encode(password))
                        .fullName(name)
                        .role(role)
                        .branch(branch)
                        .enabled(true)
                        .passwordChangeRequired(true)
                        .build();
                userRepository.save(user);
                importedCount++;
            } else if (overwriteExisting) {
                // Overwrite / Update
                User existing = existingOpt.get();
                existing.setFullName(name);
                existing.setRole(role);
                existing.setBranch(branch);
                if (item.getPassword() != null && !item.getPassword().isBlank()) {
                    existing.setPassword(passwordEncoder.encode(item.getPassword().trim()));
                    existing.setPasswordChangeRequired(true);
                }
                userRepository.save(existing);
                updatedCount++;
            }
        }

        if (importedCount > 0 || updatedCount > 0) {
            auditService.log(getCurrentActor(), "USER_BULK_IMPORT", "User", "BULK",
                    "Bulk imported " + importedCount + " new users and updated " + updatedCount + " existing users from Excel");
        }

        return Map.of(
                "importedCount", importedCount,
                "updatedCount", updatedCount,
                "totalProcessed", importedCount + updatedCount
        );
    }

    @Transactional
    public void unlockUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + id));

        user.unlockAccount();
        userRepository.save(user);

        String actorName = getCurrentActor();
        auditService.log(actorName, "USER_MANUALLY_UNLOCKED", "User", user.getEmployeeId(),
                "User account '" + user.getFullName() + "' (" + user.getEmployeeId() + ") was manually unlocked by admin");
    }

    private UserResponseDto mapToDto(User user) {
        return UserResponseDto.builder()
                .id(user.getId())
                .employeeId(user.getEmployeeId())
                .username(user.getEmployeeId())
                .fullName(user.getFullName())
                .enabled(user.isEnabled())
                .passwordChangeRequired(user.isPasswordChangeRequired())
                .locked(user.isAccountLocked())
                .failedLoginAttempts(user.getFailedLoginAttempts())
                .accountLockedUntil(user.getAccountLockedUntil())
                .roleId(user.getRole() != null ? user.getRole().getId() : null)
                .roleName(user.getRole() != null ? user.getRole().getName() : "")
                .roleDescription(user.getRole() != null ? user.getRole().getDescription() : "")
                .branchId(user.getBranch() != null ? user.getBranch().getId() : null)
                .branchCode(user.getBranch() != null ? user.getBranch().getBranchCode() : "N/A")
                .branchName(user.getBranch() != null ? user.getBranch().getBranchName() : "N/A")
                .zoneId(user.getBranch() != null ? user.getBranch().getZoneId() : null)
                .zoneName(user.getBranch() != null ? user.getBranch().getZoneName() : null)
                .build();
    }

    private String getCellValueAsString(Cell cell) {
        if (cell == null) return "";
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue().trim();
            case NUMERIC -> {
                double val = cell.getNumericCellValue();
                if (val == (long) val) {
                    yield String.valueOf((long) val);
                } else {
                    yield String.valueOf(val);
                }
            }
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            case FORMULA -> {
                try {
                    yield cell.getStringCellValue().trim();
                } catch (Exception e) {
                    yield String.valueOf((long) cell.getNumericCellValue());
                }
            }
            default -> "";
        };
    }

    private boolean isRowEmpty(Row row) {
        if (row == null) return true;
        for (int c = row.getFirstCellNum(); c < row.getLastCellNum(); c++) {
            Cell cell = row.getCell(c);
            if (cell != null && cell.getCellType() != CellType.BLANK && !getCellValueAsString(cell).trim().isEmpty()) {
                return false;
            }
        }
        return true;
    }
}
