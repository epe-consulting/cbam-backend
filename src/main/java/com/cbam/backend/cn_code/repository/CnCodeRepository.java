package com.cbam.backend.cn_code.repository;

import com.cbam.backend.cn_code.persistence.entity.CnCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CnCodeRepository extends JpaRepository<CnCode, Long> {

    Optional<CnCode> findByCnCode(String cnCode);

    List<CnCode> findByIsActiveTrueOrderBySortOrderAsc();

    List<CnCode> findAllByOrderBySortOrderAsc();

    List<CnCode> findBySectorAndIsActiveTrueOrderBySortOrderAsc(String sector);
}
