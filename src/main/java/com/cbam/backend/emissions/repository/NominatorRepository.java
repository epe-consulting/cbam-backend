package com.cbam.backend.emissions.repository;

import com.cbam.backend.emissions.persistence.entity.Nominator;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NominatorRepository extends JpaRepository<Nominator, Long> {

    Optional<Nominator> findByNominator(String nominator);

    boolean existsByNominator(String nominator);

    List<Nominator> findByCreatedByUserIsNullOrCreatedByUser_IdOrderById(Long userId);

    Page<Nominator> findByCreatedByUserIsNullOrCreatedByUser_IdOrderById(Long userId, Pageable pageable);
}
