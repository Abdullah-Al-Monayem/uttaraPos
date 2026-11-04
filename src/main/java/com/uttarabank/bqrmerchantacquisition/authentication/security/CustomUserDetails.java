package com.uttarabank.bqrmerchantacquisition.authentication.security;

import com.uttarabank.bqrmerchantacquisition.domain.user.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;

public class CustomUserDetails implements UserDetails {

    private static final long serialVersionUID = 1L;

    private final User user;
    private final String branchName;

    public CustomUserDetails(User user) {
        this.user = user;
        if (user.getBranch() != null) {
            this.branchName = user.getBranch().getBranchName();
        } else {
            this.branchName = "N/A";
        }
    }

    public User getUser() {
        return user;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        if (user.getRole() == null || user.getRole().getName() == null) {
            return Collections.emptyList();
        }
        String roleName = user.getRole().getName();
        java.util.Set<GrantedAuthority> authorities = new java.util.HashSet<>();
        authorities.add(new SimpleGrantedAuthority(roleName));
        if (!roleName.startsWith("ROLE_")) {
            authorities.add(new SimpleGrantedAuthority("ROLE_" + roleName));
        } else {
            authorities.add(new SimpleGrantedAuthority(roleName.substring(5)));
        }

        if (user.getRole().getPermissions() != null) {
            for (com.uttarabank.bqrmerchantacquisition.domain.role.Permission p : user.getRole().getPermissions()) {
                if (p.getCode() != null && !p.getCode().isBlank()) {
                    authorities.add(new SimpleGrantedAuthority(p.getCode().trim().toUpperCase()));
                }
            }
        }
        return authorities;
    }

    @Override
    public String getPassword() {
        return user.getPassword();
    }

    @Override
    public String getUsername() {
        return user.getUsername();
    }

    public String getUserCode() {
        return user.getBranch() != null ? user.getBranch().getBranchCode() : "N/A";
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return user == null || !user.isAccountLocked();
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return user.isEnabled();
    }

    public boolean isPasswordChangeRequired() {
        return user != null && user.isPasswordChangeRequired();
    }

    public String getFullName() {
        return user != null ? user.getFullName() : "";
    }

    public String getBranchName() {
        return this.branchName;
    }

    // Spring Security's SessionRegistry (used to enforce maximumSessions) groups a user's concurrent
    // sessions by principal-object equality. Since a new CustomUserDetails instance is created on every
    // login (and by DynamicSecurityContextFilter on every request), the default identity-based equals()
    // would make the registry treat each one as a different user, silently defeating the session cap
    // entirely. Basing equality on the immutable username makes all sessions for the same account group
    // together correctly.
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CustomUserDetails other)) return false;
        return getUsername() != null && getUsername().equals(other.getUsername());
    }

    @Override
    public int hashCode() {
        return getUsername() != null ? getUsername().hashCode() : 0;
    }
}
