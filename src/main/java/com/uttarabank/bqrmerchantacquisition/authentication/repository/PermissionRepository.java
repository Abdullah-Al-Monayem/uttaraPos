package com.uttarabank.bqrmerchantacquisition.authentication.repository;

import com.uttarabank.bqrmerchantacquisition.domain.role.Permission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PermissionRepository extends JpaRepository<Permission, Long> {
    
    Optional<Permission> findByCode(String code);

    List<Permission> findByModuleOrderByActionType(String module);

    List<Permission> findAllByOrderByModuleAscActionTypeAsc();
}
