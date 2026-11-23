package com.cbam.backend.cost_calculator.service;

import org.junit.jupiter.api.Test;
import web.dto.request.CostCalculatorRequest;
import web.dto.response.CostCalculatorResponse;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Free-allocation adjustment in the backend cost calculator.
 * <p>
 * The sources contain no worked example for this screening calculation, so the test uses the
 * formula and the 2026 CBAM factor of Guidance Document No. 4 (Eq. (2) p. 11, Table 2-1 p. 13:
 * CBAM factor 2026 = 97,5 %, CSCF 1,0) with simple input numbers chosen for the test.
 */
class CostCalculatorServiceTest {

    private final CostCalculatorService service =
            new CostCalculatorService(new BigDecimal("1200"), new BigDecimal("80"));

    @Test
    void cbamFactor2026IsGuidance04Value() {
        // Guidance Doc. No. 4, Table 2-1, p. 13: 2026 → 97,5 %
        assertThat(CostCalculatorService.CBAM_FACTOR_2026).isEqualByComparingTo("0.975");
    }

    @Test
    void freeAllocationUsesBenchmarkTimesCbamFactor() {
        CostCalculatorRequest req = new CostCalculatorRequest();
        req.setProductCategoryCode("ALUMINIUM");
        req.setProductDescription("test");
        req.setAnnualQuantity(new BigDecimal("100"));
        req.setDefaultSpecificEmbeddedEmissions(new BigDecimal("2.0"));
        req.setActualSpecificEmbeddedEmissions(new BigDecimal("1.5"));
        req.setProductBenchmark(new BigDecimal("1.0"));
        req.setCertificatePriceEur(new BigDecimal("80"));
        req.setVerificationCostBam(BigDecimal.ZERO);

        CostCalculatorResponse res = service.calculate(req);

        // free allocation per tonne = 1.0 × 0.975 (× CSCF 1.0)
        assertThat(res.getFreeAllocationPerUnit()).isEqualByComparingTo("0.975");
        // default: 100 t × (2.0 − 0.975) = 102.5 certificates × 80 € = 8 200 €
        assertThat(res.getDefaultPathCertificates()).isEqualByComparingTo("102.5");
        assertThat(res.getDefaultPathCbamCostEur()).isEqualByComparingTo("8200.00");
        // actual: 100 t × (1.5 − 0.975) = 52.5 certificates × 80 € = 4 200 €
        assertThat(res.getActualPathCertificates()).isEqualByComparingTo("52.5");
        assertThat(res.getActualPathCbamCostEur()).isEqualByComparingTo("4200.00");
    }

    @Test
    void certificatesNeverNegative() {
        CostCalculatorRequest req = new CostCalculatorRequest();
        req.setProductCategoryCode("ALUMINIUM");
        req.setProductDescription("test");
        req.setAnnualQuantity(new BigDecimal("100"));
        req.setDefaultSpecificEmbeddedEmissions(new BigDecimal("0.5"));
        req.setActualSpecificEmbeddedEmissions(new BigDecimal("0.5"));
        req.setProductBenchmark(new BigDecimal("1.0"));
        req.setCertificatePriceEur(new BigDecimal("80"));
        req.setVerificationCostBam(BigDecimal.ZERO);

        CostCalculatorResponse res = service.calculate(req);

        // 0.5 − 0.975 < 0 → floored at 0
        assertThat(res.getDefaultPathCertificates()).isEqualByComparingTo("0");
        assertThat(res.getActualPathCertificates()).isEqualByComparingTo("0");
    }
}
