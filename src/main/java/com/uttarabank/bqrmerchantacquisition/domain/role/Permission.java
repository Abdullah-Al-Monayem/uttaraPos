package com.uttarabank.bqrmerchantacquisition.domain.role;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "permissions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Permission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "permission_code", nullable = false, unique = true, length = 100)
    private String code;

    @Column(name = "permission_name", nullable = false, length = 150)
    private String name;

    @Column(name = "module_name", nullable = false, length = 100)
    private String module;

    @Column(name = "action_type", nullable = false, length = 50)
    private String actionType; // VIEW, CREATE, EDIT, DELETE, CHECK, APPROVE, EXPORT, IMPORT, MANAGE

    @Column(name = "description", length = 255)
    private String description;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;
}
