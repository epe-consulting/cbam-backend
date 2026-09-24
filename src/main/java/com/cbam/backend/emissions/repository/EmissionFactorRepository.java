package com.cbam.backend.emissions.repository;

import com.cbam.backend.emissions.persistence.entity.EmissionFactor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmissionFactorRepository extends JpaRepository<EmissionFactor, Long> {

    List<EmissionFactor> findBySector(String sector);

    List<EmissionFactor> findBySectorAndSubsector(String sector, String subsector);

    List<EmissionFactor> findBySectorAndSubsectorAndSubsubsector(String sector, String subsector, String subsubsector);

    List<EmissionFactor> findByEmissionFactorName(String emissionFactorName);

    @Query("SELECT e FROM EmissionFactor e WHERE e.createdByUser IS NULL OR e.createdByUser.id = :userId ORDER BY e.id")
    List<EmissionFactor> findByCreatedByUserIsNullOrCreatedByUser_IdOrderById(@Param("userId") Long userId);

    List<EmissionFactor> findBySectorAndCreatedByUserIsNullOrCreatedByUser_Id(String sector, Long userId);

    List<EmissionFactor> findBySectorAndSubsectorAndCreatedByUserIsNullOrCreatedByUser_Id(String sector, String subsector, Long userId);

    List<EmissionFactor> findBySectorAndSubsectorAndSubsubsectorAndCreatedByUserIsNullOrCreatedByUser_Id(String sector, String subsector, String subsubsector, Long userId);

    List<EmissionFactor> findByEmissionFactorNameAndCreatedByUserIsNullOrCreatedByUser_Id(String emissionFactorName, Long userId);

    // Lookup for fuel-step dropdowns (distinct values; system Defra data)
    @Query("SELECT DISTINCT e.sector FROM EmissionFactor e ORDER BY e.sector")
    List<String> findDistinctSectors();

    @Query("SELECT DISTINCT e.subsector FROM EmissionFactor e WHERE e.sector = :sector AND e.subsector IS NOT NULL ORDER BY e.subsector")
    List<String> findDistinctSubsectorsBySector(@Param("sector") String sector);

    @Query("SELECT DISTINCT e.subsubsector FROM EmissionFactor e WHERE e.sector = :sector AND e.subsector = :subsector AND e.subsubsector IS NOT NULL ORDER BY e.subsubsector")
    List<String> findDistinctSubsubsectorsBySectorAndSubsector(@Param("sector") String sector, @Param("subsector") String subsector);

    @Query("""
            SELECT DISTINCT e.emissionFactorName
            FROM EmissionFactor e
            JOIN e.emissionFactorType eft
            WHERE e.sector = :sector
              AND e.subsector = :subsector
              AND (e.subsubsector = :subsubsector OR (e.subsubsector IS NULL AND :subsubsector IS NULL))
              AND eft.emissionFactorType = 'Main'
            ORDER BY e.emissionFactorName
            """)
    List<String> findDistinctEmissionFactorNamesBySectorAndSubsectorAndSubsubsector(@Param("sector") String sector, @Param("subsector") String subsector, @Param("subsubsector") String subsubsector);

    @Query("""
            SELECT DISTINCT d.denominator
            FROM EmissionFactor e
            JOIN e.denominator d
            JOIN e.emissionFactorType eft
            WHERE e.sector = :sector
              AND e.subsector = :subsector
              AND (e.subsubsector = :subsubsector OR (e.subsubsector IS NULL AND :subsubsector IS NULL))
              AND e.emissionFactorName = :emissionFactorName
              AND eft.emissionFactorType = 'Main'
            ORDER BY d.denominator
            """)
    List<String> findDistinctDenominatorsBySectorAndSubsectorAndSubsubsectorAndEmissionFactorName(@Param("sector") String sector, @Param("subsector") String subsector, @Param("subsubsector") String subsubsector, @Param("emissionFactorName") String emissionFactorName);

    Optional<EmissionFactor> findFirstBySectorAndSubsectorAndSubsubsectorAndEmissionFactorNameAndDenominator_DenominatorAndEmissionFactorType_EmissionFactorType(
            String sector,
            String subsector,
            String subsubsector,
            String emissionFactorName,
            String denominator,
            String emissionFactorType
    );

    /**
     * Finds the grid electricity emission factor by country (subsubsector).
     * Filters: subsubsector = country, type = 'Main', year.
     * Only returns 'kWh (Net CV)' or 'kWh' denominators.
     * Orders: 'kWh (Net CV)' first, 'kWh' second.
     */
    @Query("""
            SELECT e FROM EmissionFactor e
            JOIN e.emissionFactorType eft
            JOIN e.emissionFactorValue efv
            JOIN e.denominator d
            WHERE e.subsubsector = :country
              AND eft.emissionFactorType = 'Main'
              AND efv.year = :year
              AND d.denominator IN ('kWh (Net CV)', 'kWh')
            ORDER BY CASE d.denominator
                       WHEN 'kWh (Net CV)' THEN 1
                       ELSE 2
                     END
            """)
    List<EmissionFactor> findByCountryAndYear(
            @Param("country") String country,
            @Param("year") Integer year
    );

    /**
     * Fallback: finds the grid electricity emission factor by country (subsubsector)
     * using the latest available year when the exact year has no data.
     */
    @Query("""
            SELECT e FROM EmissionFactor e
            JOIN e.emissionFactorType eft
            JOIN e.emissionFactorValue efv
            JOIN e.denominator d
            WHERE e.subsubsector = :country
              AND eft.emissionFactorType = 'Main'
              AND d.denominator IN ('kWh (Net CV)', 'kWh')
            ORDER BY efv.year DESC,
                     CASE d.denominator
                       WHEN 'kWh (Net CV)' THEN 1
                       ELSE 2
                     END
            """)
    List<EmissionFactor> findByCountryLatest(
            @Param("country") String country
    );

    /**
     * Finds the emission factor for own-plant electricity by fuel type.
     * Filters: emission_factor_name, type = 'Main', year, denominator = 'kWh'.
     */
    @Query("""
            SELECT e FROM EmissionFactor e
            JOIN e.emissionFactorType eft
            JOIN e.emissionFactorValue efv
            JOIN e.denominator d
            WHERE e.emissionFactorName = :emissionFactorName
              AND eft.emissionFactorType = 'Main'
              AND efv.year = :year
              AND d.denominator = 'kWh'
            """)
    Optional<EmissionFactor> findByFuelNameAndYear(
            @Param("emissionFactorName") String emissionFactorName,
            @Param("year") Integer year
    );
}
