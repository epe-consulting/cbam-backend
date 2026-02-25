package com.cbam.backend.product_category.repository;

import com.cbam.backend.product_category.persistence.entity.ProductCategory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductCategoryRepository extends JpaRepository<ProductCategory, Long> {

    Optional<ProductCategory> findByCode(String code);

    boolean existsByCode(String code);

    List<ProductCategory> findByIsActiveTrueOrderBySortOrderAsc();

    List<ProductCategory> findAllByOrderBySortOrderAsc();

    Page<ProductCategory> findAllByOrderBySortOrderAsc(Pageable pageable);
}
