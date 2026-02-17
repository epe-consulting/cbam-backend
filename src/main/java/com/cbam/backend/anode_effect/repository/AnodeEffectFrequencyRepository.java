package com.cbam.backend.anode_effect.repository;

import com.cbam.backend.anode_effect.persistence.entity.AnodeEffectFrequency;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AnodeEffectFrequencyRepository extends JpaRepository<AnodeEffectFrequency, Long> {

    Optional<AnodeEffectFrequency> findByTechnologyCode(String technologyCode);
}
