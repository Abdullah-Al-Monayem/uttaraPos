package com.uttarabank.bqrmerchantacquisition.system.repository;

import com.uttarabank.bqrmerchantacquisition.system.domain.ConfigurationCategory;
import com.uttarabank.bqrmerchantacquisition.system.domain.SystemConfiguration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SystemConfigurationRepository extends JpaRepository<SystemConfiguration, Long> {

    Optional<SystemConfiguration> findByConfigKey(String configKey);

    boolean existsByConfigKey(String configKey);

    List<SystemConfiguration> findAllByOrderByCategoryAscDisplayNameAsc();

    List<SystemConfiguration> findByCategoryOrderByDisplayNameAsc(ConfigurationCategory category);

    @Query("SELECT c FROM SystemConfiguration c WHERE " +
           "(:category IS NULL OR c.category = :category) AND " +
           "(:searchTerm IS NULL OR :searchTerm = '' OR " +
           "LOWER(c.configKey) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(c.displayName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(c.description) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
           "ORDER BY c.category ASC, c.displayName ASC")
    List<SystemConfiguration> searchConfigurations(
            @Param("category") ConfigurationCategory category,
            @Param("searchTerm") String searchTerm
    );

    long countByEnabledTrue();

    long countByEnabledFalse();

    long countByCategory(ConfigurationCategory category);
}
