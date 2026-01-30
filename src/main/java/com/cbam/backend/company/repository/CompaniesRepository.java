package com.cbam.backend.company.repository;

import com.cbam.backend.company.persistence.entity.Companies;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CompaniesRepository extends JpaRepository<Companies, Long> {

    Optional<Companies> findById(Long id);

    Optional<Companies> findByName(String name);

    boolean existsByName(String name);
}