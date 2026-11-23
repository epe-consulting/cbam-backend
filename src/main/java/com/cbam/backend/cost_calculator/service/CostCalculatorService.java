package com.cbam.backend.cost_calculator.service;

import com.cbam.backend.common.exceptions.BadRequestException;
import com.cbam.backend.common.service.AbstractLoggingService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import web.dto.request.CostCalculatorRequest;
import web.dto.response.CostCalculatorDefaultsResponse;
import web.dto.response.CostCalculatorResponse;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Compares annual CBAM certificate cost under EU default values vs actual (verified) SEE,
 * including Panonia platform fee and verifier cost on the actual path.
 * <p>
 * Certificate estimate follows the definitive-period structure:
 * certificates ≈ quantity × max(0, SEE − productBenchmark × cbamFactor)
 * then × published certificate price (EUR / tCO₂e).
 */
@Service
public class CostCalculatorService extends AbstractLoggingService {

    /** Official BAM peg: 1 EUR = 1.95583 BAM */
    private static final BigDecimal BAM_PER_EUR = new BigDecimal("1.95583");
    private static final int MONEY_SCALE = 2;
    private static final int EMISSION_SCALE = 4;

    /**
     * CBAM factor for calendar year 2026 = share of free allocation still granted (97.5 %).
     * Source: Guidance Document No. 4 (Free allocation adjustment), Eq. (2) p. 11 and Table 2-1 p. 13.
     * The binding value is in Directive 2003/87/EC Art. 10a(1a) as amended, which is not in
     * docs/cbam-sources (only the 2003 original is). CSCF 2026 = 1.0 (same table, preliminary).
     * Decreases in later years as free allocation is phased out.
     */
    static final BigDecimal CBAM_FACTOR_2026 = new BigDecimal("0.975");

    private final BigDecimal platformAnnualFeeBam;
    private final BigDecimal certificatePriceEur;
    private final Map<String, CategoryDefaults> categoryDefaults;

    public CostCalculatorService(
            @Value("${cbam.cost-calculator.platform-annual-fee-bam:1200}") BigDecimal platformAnnualFeeBam,
            @Value("${cbam.cost-calculator.certificate-price-eur:82.32}") BigDecimal certificatePriceEur
    ) {
        this.platformAnnualFeeBam = platformAnnualFeeBam;
        this.certificatePriceEur = certificatePriceEur;
        this.categoryDefaults = buildCategoryDefaults();
    }

    public CostCalculatorDefaultsResponse getDefaults() {
        List<CostCalculatorDefaultsResponse.ProductCategoryCostDefaults> categories = categoryDefaults.values().stream()
                .map(c -> CostCalculatorDefaultsResponse.ProductCategoryCostDefaults.builder()
                        .code(c.code())
                        .name(c.name())
                        .quantityUnit(c.quantityUnit())
                        .suggestedDefaultSee(c.defaultSeeWithMarkup())
                        .suggestedActualSee(c.actualSee())
                        .suggestedVerificationCostBam(c.verificationCostBam())
                        .productBenchmark(c.productBenchmark())
                        .markupPercent(c.markupPercent())
                        .notes(c.notes())
                        .build())
                .toList();

        return CostCalculatorDefaultsResponse.builder()
                .platformAnnualFeeBam(platformAnnualFeeBam)
                .platformAnnualFeeEur(bamToEur(platformAnnualFeeBam))
                .bamToEurRate(BigDecimal.ONE.divide(BAM_PER_EUR, 6, RoundingMode.HALF_UP))
                .certificatePriceEur(certificatePriceEur)
                .certificatePriceLabel("EU CBAM Q3 2026 published price (€82.32 / tCO₂e)")
                .cbamFactor(CBAM_FACTOR_2026)
                .cbamFactorYear(2026)
                .defaultMarkupPercent(10)
                .quantityUnitHint("Use tonnes for goods; MWh for electricity. Defaults already include the 2026 default-value mark-up.")
                .categories(categories)
                .build();
    }

    public CostCalculatorResponse calculate(CostCalculatorRequest request) {
        if (request.getWebsite() != null && !request.getWebsite().isBlank()) {
            throw new BadRequestException("Invalid request");
        }

        String code = request.getProductCategoryCode().trim().toUpperCase();
        CategoryDefaults category = categoryDefaults.get(code);
        if (category == null) {
            throw new BadRequestException("Unknown product category: " + request.getProductCategoryCode());
        }

        BigDecimal quantity = request.getAnnualQuantity();
        BigDecimal defaultSee = firstNonNull(request.getDefaultSpecificEmbeddedEmissions(), category.defaultSeeWithMarkup());
        BigDecimal actualSee = firstNonNull(request.getActualSpecificEmbeddedEmissions(), category.actualSee());
        BigDecimal verificationBam = firstNonNull(request.getVerificationCostBam(), category.verificationCostBam());
        BigDecimal certPrice = firstNonNull(request.getCertificatePriceEur(), certificatePriceEur);
        BigDecimal benchmark = firstNonNull(request.getProductBenchmark(), category.productBenchmark());
        boolean applyFreeAllocation = request.getApplyFreeAllocation() == null || Boolean.TRUE.equals(request.getApplyFreeAllocation());

        BigDecimal freeAllocPerTonne = applyFreeAllocation
                ? benchmark.multiply(CBAM_FACTOR_2026).setScale(EMISSION_SCALE, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(EMISSION_SCALE, RoundingMode.HALF_UP);

        BigDecimal defaultNetSee = maxZero(defaultSee.subtract(freeAllocPerTonne));
        BigDecimal actualNetSee = maxZero(actualSee.subtract(freeAllocPerTonne));

        BigDecimal defaultCertificates = quantity.multiply(defaultNetSee).setScale(EMISSION_SCALE, RoundingMode.HALF_UP);
        BigDecimal actualCertificates = quantity.multiply(actualNetSee).setScale(EMISSION_SCALE, RoundingMode.HALF_UP);

        BigDecimal defaultCbamEur = money(defaultCertificates.multiply(certPrice));
        BigDecimal actualCbamEur = money(actualCertificates.multiply(certPrice));
        BigDecimal platformEur = bamToEur(platformAnnualFeeBam);
        BigDecimal verificationEur = bamToEur(verificationBam);

        BigDecimal actualTotalEur = money(actualCbamEur.add(platformEur).add(verificationEur));
        BigDecimal defaultTotalEur = defaultCbamEur;
        BigDecimal savingsEur = money(defaultTotalEur.subtract(actualTotalEur));
        boolean preferActual = savingsEur.compareTo(BigDecimal.ZERO) > 0;

        String recommendation = preferActual ? "ACTUAL_CBAM" : "DEFAULT_VALUES";
        String message = preferActual
                ? String.format(
                "Measuring actual emissions with Panonia looks cheaper by about %s BAM/year (≈ %s EUR), after 2026 free-allocation adjustment.",
                money(savingsEur.multiply(BAM_PER_EUR)), savingsEur)
                : String.format(
                "Using EU default values looks cheaper by about %s BAM/year (≈ %s EUR) for this volume, after 2026 free-allocation adjustment.",
                money(savingsEur.abs().multiply(BAM_PER_EUR)), savingsEur.abs());

        return CostCalculatorResponse.builder()
                .productCategoryCode(category.code())
                .productCategoryName(category.name())
                .productDescription(request.getProductDescription().trim())
                .annualQuantity(quantity)
                .quantityUnit(category.quantityUnit())
                .defaultSpecificEmbeddedEmissions(defaultSee)
                .actualSpecificEmbeddedEmissions(actualSee)
                .productBenchmark(benchmark)
                .cbamFactor(CBAM_FACTOR_2026)
                .freeAllocationPerUnit(freeAllocPerTonne)
                .defaultNetSeeAfterFreeAllocation(defaultNetSee)
                .actualNetSeeAfterFreeAllocation(actualNetSee)
                .certificatePriceEur(certPrice)
                .defaultPathCertificates(defaultCertificates)
                .actualPathCertificates(actualCertificates)
                .defaultPathCbamCostEur(defaultCbamEur)
                .defaultPathCbamCostBam(eurToBam(defaultCbamEur))
                .actualPathCbamCostEur(actualCbamEur)
                .actualPathCbamCostBam(eurToBam(actualCbamEur))
                .platformFeeBam(platformAnnualFeeBam)
                .platformFeeEur(platformEur)
                .verificationCostBam(verificationBam)
                .verificationCostEur(verificationEur)
                .actualPathTotalCostEur(actualTotalEur)
                .actualPathTotalCostBam(eurToBam(actualTotalEur))
                .savingsEur(savingsEur)
                .savingsBam(eurToBam(savingsEur))
                .recommendation(recommendation)
                .recommendationMessage(message)
                .disclaimer(
                        "Informative screening estimate for 2026. "
                                + "Certificates ≈ quantity × max(0, SEE − product benchmark × CBAM factor 97.5% (Guidance Doc. No. 4, Table 2-1; CSCF 1.0)). "
                                + "Default SEE values are sector references already including the 2026 default-value mark-up (10%, or 1% for fertilisers) "
                                + "aligned with Commission definitive-period practice; replace with the official default for your exact CN code and country of origin when available. "
                                + "Does not deduct a carbon price already paid abroad. Not a CBAM declaration or legal advice.")
                .build();
    }

    /**
     * Reference defaults:
     * - Aluminium default 4.115 matches published 2026 worked example (profiles / mark-up included).
     * - Other sectors: order-of-magnitude from public CBAM default/benchmark guidance; mark-up applied.
     * - Product benchmarks: indicative Annex product benchmarks used only for free-allocation adjustment.
     */
    private static Map<String, CategoryDefaults> buildCategoryDefaults() {
        Map<String, CategoryDefaults> map = new LinkedHashMap<>();
        map.put("ALUMINIUM", new CategoryDefaults(
                "ALUMINIUM", "Aluminium", "t",
                bd("4.115"), bd("1.500"), bd("1.490"), bd("5000"), 10,
                "Default 4.115 tCO₂e/t matches a published 2026 aluminium profiles example (incl. 10% mark-up). "
                        + "Actual ~1.5 assumes efficient secondary-heavy production — replace with your verified SEE."));
        map.put("IRON_AND_STEEL", new CategoryDefaults(
                "IRON_AND_STEEL", "Iron and Steel", "t",
                bd("2.210"), bd("0.650"), bd("1.310"), bd("6000"), 10,
                "Default ≈ BF-BOF style goods with 2026 mark-up. Actual ~0.65 reflects efficient EAF/scrap route — adjust to your mill."));
        map.put("CEMENT", new CategoryDefaults(
                "CEMENT", "Cement", "t",
                bd("0.850"), bd("0.620"), bd("0.693"), bd("4500"), 10,
                "Default ≈ grey cement / clinker blend with mark-up. Actual assumes a more efficient kiln — replace with installation data."));
        map.put("FERTILIZERS", new CategoryDefaults(
                "FERTILIZERS", "Fertilizers", "t",
                bd("2.525"), bd("1.900"), bd("1.570"), bd("5500"), 1,
                "Fertilisers use a 1% default mark-up in 2026. Values are ammonia/nitrate-order references — use CN-specific official defaults when known."));
        map.put("HYDROGEN", new CategoryDefaults(
                "HYDROGEN", "Hydrogen", "t",
                bd("11.000"), bd("3.000"), bd("6.840"), bd("7000"), 10,
                "Default ≈ grey hydrogen intensity with mark-up. Actual ~3 assumes lower-carbon production — replace with verified SEE."));
        map.put("ELECTRICITY", new CategoryDefaults(
                "ELECTRICITY", "Electricity", "MWh",
                bd("0.770"), bd("0.400"), bd("0.000"), bd("4000"), 10,
                "Quantity in MWh. Grid-style default with mark-up; free-allocation benchmark set to 0 for this screening estimate."));
        return map;
    }

    private BigDecimal bamToEur(BigDecimal bam) {
        return money(bam.divide(BAM_PER_EUR, 6, RoundingMode.HALF_UP));
    }

    private BigDecimal eurToBam(BigDecimal eur) {
        return money(eur.multiply(BAM_PER_EUR));
    }

    private static BigDecimal money(BigDecimal value) {
        return value.setScale(MONEY_SCALE, RoundingMode.HALF_UP);
    }

    private static BigDecimal bd(String value) {
        return new BigDecimal(value);
    }

    private static BigDecimal firstNonNull(BigDecimal preferred, BigDecimal fallback) {
        return preferred != null ? preferred : fallback;
    }

    private static BigDecimal maxZero(BigDecimal value) {
        return value.compareTo(BigDecimal.ZERO) < 0
                ? BigDecimal.ZERO.setScale(EMISSION_SCALE, RoundingMode.HALF_UP)
                : value.setScale(EMISSION_SCALE, RoundingMode.HALF_UP);
    }

    private record CategoryDefaults(
            String code,
            String name,
            String quantityUnit,
            BigDecimal defaultSeeWithMarkup,
            BigDecimal actualSee,
            BigDecimal productBenchmark,
            BigDecimal verificationCostBam,
            int markupPercent,
            String notes
    ) {}
}
