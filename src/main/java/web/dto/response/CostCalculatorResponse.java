package web.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CostCalculatorResponse {

    private String productCategoryCode;
    private String productCategoryName;
    private String productDescription;
    private BigDecimal annualQuantity;
    private String quantityUnit;

    private BigDecimal defaultSpecificEmbeddedEmissions;
    private BigDecimal actualSpecificEmbeddedEmissions;
    private BigDecimal productBenchmark;
    private BigDecimal cbamFactor;
    private BigDecimal freeAllocationPerUnit;
    private BigDecimal defaultNetSeeAfterFreeAllocation;
    private BigDecimal actualNetSeeAfterFreeAllocation;
    private BigDecimal certificatePriceEur;

    private BigDecimal defaultPathCertificates;
    private BigDecimal actualPathCertificates;

    private BigDecimal defaultPathCbamCostEur;
    private BigDecimal defaultPathCbamCostBam;

    private BigDecimal actualPathCbamCostEur;
    private BigDecimal actualPathCbamCostBam;
    private BigDecimal platformFeeBam;
    private BigDecimal platformFeeEur;
    private BigDecimal verificationCostBam;
    private BigDecimal verificationCostEur;
    private BigDecimal actualPathTotalCostEur;
    private BigDecimal actualPathTotalCostBam;

    private BigDecimal savingsEur;
    private BigDecimal savingsBam;
    private String recommendation;
    private String recommendationMessage;
    private String disclaimer;
}
