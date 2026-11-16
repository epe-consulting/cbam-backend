package com.cbam.backend.defaultvalue.repository;

import com.cbam.backend.defaultvalue.persistence.entity.CountryAlias;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository for {@link CountryAlias}.
 */
@Repository
public interface CountryAliasRepository extends JpaRepository<CountryAlias, Long> {

  /** Alias of an app country name (case-insensitive). */
  Optional<CountryAlias> findFirstByAppCountryIgnoreCase(String appCountry);
}
