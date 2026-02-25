package com.cbam.backend.product_category.service;

import com.cbam.backend.common.exceptions.ConflictException;
import com.cbam.backend.common.exceptions.NotFoundException;
import com.cbam.backend.common.service.AbstractLoggingService;
import com.cbam.backend.product_category.persistence.entity.ProductCategory;
import com.cbam.backend.product_category.repository.ProductCategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductCategoryService extends AbstractLoggingService {

    @Autowired
    private ProductCategoryRepository productCategoryRepository;

    @Transactional
    public ProductCategory create(ProductCategory category) {
        logStart("ProductCategoryService#create");

        if (category == null) {
            log.warn("Create product category rejected: null payload");
            throw new IllegalArgumentException("Product category is required");
        }
        if (category.getCode() == null || category.getCode().isBlank()) {
            log.warn("Create product category rejected: blank code");
            throw new IllegalArgumentException("Product category code is required");
        }
        if (category.getName() == null || category.getName().isBlank()) {
            log.warn("Create product category rejected: blank name");
            throw new IllegalArgumentException("Product category name is required");
        }

        String normalizedCode = category.getCode().trim().toUpperCase();
        String normalizedName = category.getName().trim();

        if (productCategoryRepository.existsByCode(normalizedCode)) {
            log.info("Create product category rejected: code already exists code={}", normalizedCode);
            throw new ConflictException("Product category code already exists: " + normalizedCode);
        }

        category.setCode(normalizedCode);
        category.setName(normalizedName);

        if (category.getSortOrder() == null) {
            category.setSortOrder(0);
        }
        if (category.getIsActive() == null) {
            category.setIsActive(true);
        }

        ProductCategory saved = productCategoryRepository.save(category);
        log.info("Product category created: id={} code={} name={} active={} sortOrder={}",
                saved.getId(), saved.getCode(), saved.getName(), saved.getIsActive(), saved.getSortOrder());

        logEnd("ProductCategoryService#create");
        return saved;
    }

    @Transactional(readOnly = true)
    public List<ProductCategory> getAllOrdered() {
        logStart("ProductCategoryService#getAllOrdered");
        List<ProductCategory> list = productCategoryRepository.findAllByOrderBySortOrderAsc();
        log.debug("Fetched product categories: count={}", list.size());
        logEnd("ProductCategoryService#getAllOrdered");
        return list;
    }

    @Transactional(readOnly = true)
    public Page<ProductCategory> getAllOrdered(Pageable pageable) {
        logStart("ProductCategoryService#getAllOrdered");
        Page<ProductCategory> page = productCategoryRepository.findAllByOrderBySortOrderAsc(pageable);
        log.debug("Fetched product categories: count={}", page.getNumberOfElements());
        logEnd("ProductCategoryService#getAllOrdered");
        return page;
    }

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "productCategoriesActive")
    public List<ProductCategory> getActiveOrdered() {
        logStart("ProductCategoryService#getActiveOrdered");
        List<ProductCategory> list = productCategoryRepository.findByIsActiveTrueOrderBySortOrderAsc();
        log.debug("Fetched active product categories: count={}", list.size());
        logEnd("ProductCategoryService#getActiveOrdered");
        return list;
    }

    @Transactional(readOnly = true)
    public ProductCategory getById(Long id) {
        logStart("ProductCategoryService#getById");
        log.debug("Fetching product category id={}", id);

        ProductCategory category = productCategoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Product category not found: " + id));

        logEnd("ProductCategoryService#getById");
        return category;
    }

    @Transactional(readOnly = true)
    public ProductCategory getByCode(String code) {
        logStart("ProductCategoryService#getByCode");

        if (code == null || code.isBlank()) {
            log.warn("Get product category rejected: blank code");
            throw new IllegalArgumentException("Product category code is required");
        }

        String normalizedCode = code.trim().toUpperCase();
        log.debug("Fetching product category code={}", normalizedCode);

        ProductCategory category = productCategoryRepository.findByCode(normalizedCode)
                .orElseThrow(() -> new NotFoundException("Product category not found: " + normalizedCode));

        logEnd("ProductCategoryService#getByCode");
        return category;
    }
}
