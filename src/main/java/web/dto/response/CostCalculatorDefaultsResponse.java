package web.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CostCalculatorDefaultsResponse {

    private BigDecimal platformAnnualFeeBam;
    private BigDecimal platformAnnualFeeEur;
    private BigDecimal bamToEurRate;
    private BigDecimal certificatePriceEur;
    private String certificatePriceLabel;
    private BigDecimal cbamFactor;
    private int cbamFactorYear;
    private int defaultMarkupPercent;
    private String quantityUnitHint;
    private List<ProductCategoryCostDefaults> categories;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProductCategoryCostDefaults {
        private String code;
        private String name;
        private String quantityUnit;
        private BigDecimal suggestedDefaultSee;
        private BigDecimal suggestedActualSee;
        private BigDecimal suggestedVerificationCostBam;
        private BigDecimal productBenchmark;
        private int markupPercent;
        private String notes;
    }
}
