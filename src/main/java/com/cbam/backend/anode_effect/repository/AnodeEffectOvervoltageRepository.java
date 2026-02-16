package com.cbam.backend.anode_effect.repository;

import com.cbam.backend.anode_effect.persistence.entity.AnodeEffectOvervoltage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AnodeEffectOvervoltageRepository extends JpaRepository<AnodeEffectOvervoltage, Long> {

    Optional<AnodeEffectOvervoltage> findByTechnologyCode(String technologyCode);
}
