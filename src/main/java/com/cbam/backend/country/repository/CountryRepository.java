package com.cbam.backend.country.repository;

import com.cbam.backend.country.persistence.entity.Country;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CountryRepository extends JpaRepository<Country, Long> {

    List<Country> findByIsActiveTrueOrderBySortOrderAsc();

    Optional<Country> findFirstByCountryIgnoreCase(String country);
}
