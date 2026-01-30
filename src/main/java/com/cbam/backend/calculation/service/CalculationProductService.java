package com.cbam.backend.calculation.service;

import com.cbam.backend.calculation.persistence.entity.Calculation;
import com.cbam.backend.calculation.persistence.entity.CalculationProduct;
import com.cbam.backend.calculation.repository.CalculationProductRepository;
import com.cbam.backend.calculation.repository.CalculationRepository;
import com.cbam.backend.common.exceptions.NotFoundException;
import com.cbam.backend.common.service.AbstractLoggingService;
import com.cbam.backend.product_category.persistence.entity.ProductCategory;
import com.cbam.backend.product_category.repository.ProductCategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CalculationProductService extends AbstractLoggingService {

    @Autowired
    private CalculationProductRepository calculationProductRepository;

    @Autowired
    private CalculationRepository calculationRepository;

    @Autowired
    private ProductCategoryRepository productCategoryRepository;

    @Transactional
    public CalculationProduct createOrUpdate(CalculationProduct calculationProduct) {
        logStart("CalculationProductService#createOrUpdate");

        if (calculationProduct == null) {
            log.warn("Create/update calculation product rejected: null payload");
            throw new IllegalArgumentException("Calculation product is required");
        }
        if (calculationProduct.getCalculation() == null || calculationProduct.getCalculation().getId() == null) {
            log.warn("Create/update calculation product rejected: missing calculation");
            throw new IllegalArgumentException("Calculation is required");
        }
        if (calculationProduct.getProductName() == null || calculationProduct.getProductName().isBlank()) {
            log.warn("Create/update calculation product rejected: blank productName");
            throw new IllegalArgumentException("Product name is required");
        }
        if (calculationProduct.getProductCategory() == null || calculationProduct.getProductCategory().getId() == null) {
            log.warn("Create/update calculation product rejected: missing productCategory");
            throw new IllegalArgumentException("Product category is required");
        }

        // Attach managed entities so we don't pass detached entities to persist
        Long calculationId = calculationProduct.getCalculation().getId();
        Long productCategoryId = calculationProduct.getProductCategory().getId();
        Calculation calculation = calculationRepository.getReferenceById(calculationId);
        ProductCategory productCategory = productCategoryRepository.getReferenceById(productCategoryId);
        calculationProduct.setCalculation(calculation);
        calculationProduct.setProductCategory(productCategory);

        CalculationProduct saved = calculationProductRepository.save(calculationProduct);

        log.info("Calculation product saved: calculationId={} productCategoryId={} productName={}",
                saved.getCalculationId(),
                saved.getProductCategory().getId(),
                saved.getProductName());

        logEnd("CalculationProductService#createOrUpdate");
        return saved;
    }

    @Transactional(readOnly = true)
    public CalculationProduct getByCalculationId(Long calculationId) {
        logStart("CalculationProductService#getByCalculationId");
        log.debug("Fetching calculation product by calculationId={}", calculationId);

        CalculationProduct cp = calculationProductRepository.findById(calculationId)
                .orElseThrow(() -> new NotFoundException("Calculation product not found for calculationId: " + calculationId));

        logEnd("CalculationProductService#getByCalculationId");
        return cp;
    }

    @Transactional(readOnly = true)
    public List<CalculationProduct> getByProductCategoryId(Long productCategoryId) {
        logStart("CalculationProductService#getByProductCategoryId");
        log.debug("Fetching calculation products by productCategoryId={}", productCategoryId);

        List<CalculationProduct> list = calculationProductRepository.findByProductCategory_Id(productCategoryId);
        log.debug("Fetched calculation products by productCategoryId={}: count={}", productCategoryId, list.size());

        logEnd("CalculationProductService#getByProductCategoryId");
        return list;
    }

    @Transactional(readOnly = true)
    public List<CalculationProduct> getByCompanyId(Long companyId) {
        logStart("CalculationProductService#getByCompanyId");
        log.debug("Fetching calculation products by companyId={}", companyId);

        List<CalculationProduct> list = calculationProductRepository.findByCalculation_Company_Id(companyId);
        log.debug("Fetched calculation products by companyId={}: count={}", companyId, list.size());

        logEnd("CalculationProductService#getByCompanyId");
        return list;
    }

    @Transactional(readOnly = true)
    public List<CalculationProduct> getByCreatedByUserId(Long userId) {
        logStart("CalculationProductService#getByCreatedByUserId");
        log.debug("Fetching calculation products by createdByUserId={}", userId);

        List<CalculationProduct> list = calculationProductRepository.findByCalculation_CreatedByUser_Id(userId);
        log.debug("Fetched calculation products by createdByUserId={}: count={}", userId, list.size());

        logEnd("CalculationProductService#getByCreatedByUserId");
        return list;
    }
}
