package com.uttarabank.bqrmerchantacquisition.domain.location;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DivisionRepository extends JpaRepository<Division, Long> {

    List<Division> findAllByOrderByDivisionNameAsc();

    Optional<Division> findByDivisionNameIgnoreCase(String divisionName);
}
