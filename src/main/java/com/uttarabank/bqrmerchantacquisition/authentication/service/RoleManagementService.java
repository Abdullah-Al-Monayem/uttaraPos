package com.uttarabank.bqrmerchantacquisition.authentication.service;

import com.uttarabank.bqrmerchantacquisition.authentication.dto.ModulePermissionsGroupDto;
import com.uttarabank.bqrmerchantacquisition.authentication.dto.PermissionDto;
import com.uttarabank.bqrmerchantacquisition.authentication.dto.RoleFormDto;
import com.uttarabank.bqrmerchantacquisition.authentication.dto.RoleResponseDto;
import com.uttarabank.bqrmerchantacquisition.authentication.repository.PermissionRepository;
import com.uttarabank.bqrmerchantacquisition.authentication.repository.RoleRepository;
import com.uttarabank.bqrmerchantacquisition.authentication.repository.UserRepository;
import com.uttarabank.bqrmerchantacquisition.domain.role.Permission;
import com.uttarabank.bqrmerchantacquisition.domain.role.Role;
import com.uttarabank.bqrmerchantacquisition.domain.user.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class RoleManagementService {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PermissionRepository permissionRepository;
    private final com.uttarabank.bqrmerchantacquisition.audit.service.AuditService auditService;
    private final jakarta.persistence.EntityManager entityManager;

    public RoleManagementService(RoleRepository roleRepository,
                                 UserRepository userRepository,
                                 PermissionRepository permissionRepository,
                                 com.uttarabank.bqrmerchantacquisition.audit.service.AuditService auditService,
                                 jakarta.persistence.EntityManager entityManager) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.permissionRepository = permissionRepository;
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
    public List<RoleResponseDto> getAllRoles() {
        List<User> allUsers = userRepository.findAll();
        Map<Long, Long> roleUserCounts = allUsers.stream()
                .filter(u -> u.getRole() != null)
                .collect(Collectors.groupingBy(u -> u.getRole().getId(), Collectors.counting()));

        return roleRepository.findAll().stream()
                .map(role -> mapToDto(role, roleUserCounts.getOrDefault(role.getId(), 0L)))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public RoleResponseDto getRoleById(Long id) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Role not found with ID: " + id));
        long userCount = userRepository.countByRoleId(id);
        return mapToDto(role, userCount);
    }

    @Transactional(readOnly = true)
    public List<PermissionDto> getAllPermissions() {
        return permissionRepository.findAllByOrderByModuleAscActionTypeAsc().stream()
                .map(this::mapPermissionToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ModulePermissionsGroupDto> getAllGroupedPermissions() {
        List<Permission> allPermissions = permissionRepository.findAllByOrderByModuleAscActionTypeAsc();

        // LinkedHashMap to preserve orderly module layout
        Map<String, List<PermissionDto>> grouped = new LinkedHashMap<>();
        for (Permission p : allPermissions) {
            grouped.computeIfAbsent(p.getModule(), k -> new ArrayList<>()).add(mapPermissionToDto(p));
        }

        List<ModulePermissionsGroupDto> result = new ArrayList<>();
        for (Map.Entry<String, List<PermissionDto>> entry : grouped.entrySet()) {
            String module = entry.getKey();
            String icon = getModuleIcon(module);
            String desc = getModuleDescription(module);

            result.add(ModulePermissionsGroupDto.builder()
                    .moduleName(module)
                    .moduleIcon(icon)
                    .description(desc)
                    .permissions(entry.getValue())
                    .build());
        }

        return result;
    }

    @Transactional
    public void createRole(RoleFormDto dto) {
        String roleName = dto.getName().trim().toUpperCase();

        if (roleRepository.existsByName(roleName)) {
            throw new IllegalArgumentException("Role '" + roleName + "' already exists.");
        }

        Set<Permission> permissions = new HashSet<>();
        if (dto.getPermissionIds() != null && !dto.getPermissionIds().isEmpty()) {
            permissions.addAll(permissionRepository.findAllById(dto.getPermissionIds()));
        }

        Role role = Role.builder()
                .name(roleName)
                .description(dto.getDescription() != null ? dto.getDescription().trim() : "")
                .status(dto.isStatus())
                .permissions(permissions)
                .build();

        roleRepository.save(role);

        auditService.log(getCurrentActor(), "ROLE_CREATE", "Role", role.getName(),
                "Created role '" + role.getName() + "' with " + permissions.size() + " permission(s)");
    }

    @Transactional
    public void updateRole(Long id, RoleFormDto dto) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Role not found with ID: " + id));

        String roleName = dto.getName().trim().toUpperCase();

        if (!role.getName().equalsIgnoreCase(roleName) && roleRepository.existsByName(roleName)) {
            throw new IllegalArgumentException("Role '" + roleName + "' already exists.");
        }

        Set<Permission> permissions = new HashSet<>();
        if (dto.getPermissionIds() != null && !dto.getPermissionIds().isEmpty()) {
            permissions.addAll(permissionRepository.findAllById(dto.getPermissionIds()));
        }

        role.setName(roleName);
        role.setDescription(dto.getDescription() != null ? dto.getDescription().trim() : "");
        role.setStatus(dto.isStatus());
        role.setPermissions(permissions);

        roleRepository.save(role);

        auditService.log(getCurrentActor(), "ROLE_UPDATE", "Role", role.getName(),
                "Updated role '" + role.getName() + "' permissions and settings (" + permissions.size() + " permission(s))");
    }

    @Transactional
    public boolean toggleRoleStatus(Long id) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Role not found with ID: " + id));

        boolean newStatus = !role.isStatus();
        role.setStatus(newStatus);
        roleRepository.save(role);

        String action = newStatus ? "ROLE_ACTIVATE" : "ROLE_DEACTIVATE";
        auditService.log(getCurrentActor(), action, "Role", role.getName(),
                "Toggled role '" + role.getName() + "' status to " + (newStatus ? "Active" : "Inactive"));

        return newStatus;
    }

    @Transactional
    public void deleteRole(Long id) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Role not found with ID: " + id));

        if ("ROLE_ADMIN".equalsIgnoreCase(role.getName()) || "ADMIN".equalsIgnoreCase(role.getName())) {
            throw new IllegalStateException("Primary System Admin role cannot be deleted.");
        }

        long assignedUsers = userRepository.countByRoleId(id);
        if (assignedUsers > 0) {
            throw new IllegalStateException("Cannot delete role '" + role.getName() + "' because " + assignedUsers + " user(s) are currently assigned to this role. Please edit those users to assign another role first.");
        }

        // Cleanly delete from role_permissions join table
        entityManager.createNativeQuery("DELETE FROM role_permissions WHERE role_id = :rid")
                .setParameter("rid", id).executeUpdate();

        roleRepository.delete(role);
        roleRepository.flush();

        auditService.log(getCurrentActor(), "ROLE_DELETE", "Role", role.getName(),
                "Permanently deleted role '" + role.getName() + "'");
    }

    private RoleResponseDto mapToDto(Role role, long userCount) {
        List<PermissionDto> permissionDtos = role.getPermissions() != null
                ? role.getPermissions().stream().map(this::mapPermissionToDto).collect(Collectors.toList())
                : new ArrayList<>();

        List<String> permissionCodes = role.getPermissions() != null
                ? role.getPermissions().stream().map(Permission::getCode).collect(Collectors.toList())
                : new ArrayList<>();

        return RoleResponseDto.builder()
                .id(role.getId())
                .name(role.getName())
                .description(role.getDescription())
                .status(role.isStatus())
                .assignedUsersCount(userCount)
                .permissions(permissionDtos)
                .permissionCodes(permissionCodes)
                .build();
    }

    private PermissionDto mapPermissionToDto(Permission permission) {
        return PermissionDto.builder()
                .id(permission.getId())
                .code(permission.getCode())
                .name(permission.getName())
                .module(permission.getModule())
                .actionType(permission.getActionType())
                .description(permission.getDescription())
                .build();
    }

    private String getModuleIcon(String module) {
        if (module == null) return "bi-shield";
        return switch (module.toLowerCase()) {
            case "merchant applications" -> "bi-file-earmark-text";
            case "branch management" -> "bi-buildings";
            case "zone management", "zones" -> "bi-geo-alt-fill";
            case "user management" -> "bi-people";
            case "role management" -> "bi-shield-lock";
            case "system configuration", "configurations", "configuration" -> "bi-sliders";
            case "system security" -> "bi-shield-check";
            case "pos inventory" -> "bi-cpu";
            case "pos terminals", "qr & terminals", "qr code & terminals" -> "bi-display";
            case "roll paper requisitions" -> "bi-receipt-cutoff";
            case "operations & vendor" -> "bi-file-earmark-spreadsheet";
            case "notice & instructions" -> "bi-megaphone";
            case "reports & export", "reports" -> "bi-bar-chart-line";
            case "audit trail", "audit logs" -> "bi-clock-history";
            default -> "bi-grid";
        };
    }

    private String getModuleDescription(String module) {
        if (module == null) return "";
        return switch (module.toLowerCase()) {
            case "merchant applications" -> "Manage POS merchant applications, drafting, verification, and approval workflow";
            case "branch management" -> "Configure bank branches, address information, and bulk branch uploads";
            case "zone management", "zones" -> "Manage administrative network zones, regional jurisdictions, and mapped branch clusters";
            case "user management" -> "Control system officer accounts, employee IDs, and branch assignments";
            case "role management" -> "Define custom security roles and grant granular permission access";
            case "system configuration", "configurations", "configuration" -> "Manage system parameters, feature flags, and toggle operational capabilities";
            case "system security" -> "Configure login lockout policies, IP rate limiting, and session security controls";
            case "pos inventory" -> "Manage central POS hardware stock, SIM cards, and hardware-to-SIM binding";
            case "pos terminals", "qr & terminals", "qr code & terminals" -> "Manage POS terminal lifecycle, branch receiving, signed slips, and live activation";
            case "roll paper requisitions" -> "Submit, approve, and dispatch branch POS roll paper requisitions";
            case "operations & vendor" -> "Generate ITCL vendor batch export files and configuration sheets";
            case "notice & instructions" -> "View, publish, update, and archive system circulars and notices";
            case "reports & export", "reports" -> "Executive MIS dashboard reports and spreadsheet export capabilities";
            case "audit trail", "audit logs" -> "Security audit logs, user actions, and system activity records";
            default -> "";
        };
    }
}
