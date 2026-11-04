package com.uttarabank.bqrmerchantacquisition.authentication.repository;

import com.uttarabank.bqrmerchantacquisition.domain.user.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    @EntityGraph(attributePaths = {"role", "role.permissions", "branch"})
    Optional<User> findByEmployeeId(String employeeId);

    default Optional<User> findByUsername(String username) {
        return findByEmployeeId(username);
    }

    @EntityGraph(attributePaths = {"role", "branch"})
    List<User> findAll();

    @EntityGraph(attributePaths = {"role", "branch"})
    List<User> findTop5ByOrderByIdDesc();

    boolean existsByEmployeeId(String employeeId);

    default boolean existsByUsername(String username) {
        return existsByEmployeeId(username);
    }

    @Query("SELECT COUNT(u) FROM User u WHERE u.role.id = :roleId")
    long countByRoleId(@Param("roleId") Long roleId);

    @Query("SELECT COUNT(u) FROM User u WHERE u.branch.id = :branchId")
    long countByBranchId(@Param("branchId") Long branchId);

    @EntityGraph(attributePaths = {"role"})
    @Query("SELECT u FROM User u WHERE UPPER(u.role.name) LIKE '%CD_ADMIN%' ORDER BY u.fullName ASC")
    List<User> findCdAdmins();
}
