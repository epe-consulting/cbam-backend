package com.cbam.backend.calculation.dto;

import com.cbam.backend.calculation.persistence.entity.CalculationProduct;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CalculationProductResponse {

    private Long calculationId;
    private String productName;
    private Long productCategoryId;
    private String productCategoryCode;
    private String productCategoryName;
    private OffsetDateTime createdAt;
    private OffsetDateTime modifiedAt;

    public static CalculationProductResponse from(CalculationProduct entity) {
        if (entity == null) return null;
        return new CalculationProductResponse(
                entity.getCalculationId(),
                entity.getProductName(),
                entity.getProductCategory() != null ? entity.getProductCategory().getId() : null,
                entity.getProductCategory() != null ? entity.getProductCategory().getCode() : null,
                entity.getProductCategory() != null ? entity.getProductCategory().getName() : null,
                entity.getCreatedAt(),
                entity.getModifiedAt()
        );
    }
}
