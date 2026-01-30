package com.cbam.backend.calculation.repository;

import com.cbam.backend.calculation.persistence.entity.CalculationProduct;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CalculationProductRepository extends JpaRepository<CalculationProduct, Long> {

    List<CalculationProduct> findByProductCategory_Id(Long productCategoryId);

    List<CalculationProduct> findByCalculation_Company_Id(Long companyId);

    List<CalculationProduct> findByCalculation_CreatedByUser_Id(Long userId);
}