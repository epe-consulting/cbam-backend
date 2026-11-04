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

@Service
public class CostCalculatorService extends AbstractLoggingService {

    /** Official BAM peg: 1 EUR = 1.95583 BAM → EUR = BAM / 1.95583 */
    private static final BigDecimal BAM_PER_EUR = new BigDecimal("1.95583");
    private static final int MONEY_SCALE = 2;
    private static final int EMISSION_SCALE = 4;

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
                        .suggestedDefaultSee(c.defaultSee())
                        .suggestedActualSee(c.actualSee())
                        .suggestedVerificationCostBam(c.verificationCostBam())
                        .markupPercent(c.markupPercent())
                        .notes(c.notes())
                        .build())
                .toList();

        return CostCalculatorDefaultsResponse.builder()
                .platformAnnualFeeBam(platformAnnualFeeBam)
                .platformAnnualFeeEur(bamToEur(platformAnnualFeeBam))
                .bamToEurRate(BigDecimal.ONE.divide(BAM_PER_EUR, 6, RoundingMode.HALF_UP))
                .certificatePriceEur(certificatePriceEur)
                .certificatePriceLabel("EU CBAM Q3 2026 published price")
                .defaultMarkupPercent(10)
                .quantityUnitHint("Use tonnes for goods; MWh for electricity.")
                .categories(categories)
                .build();
    }

    public CostCalculatorResponse calculate(CostCalculatorRequest request) {
        // Honeypot: bots that autofill hidden fields are rejected quietly.
        if (request.getWebsite() != null && !request.getWebsite().isBlank()) {
            throw new BadRequestException("Invalid request");
        }

        String code = request.getProductCategoryCode().trim().toUpperCase();
        CategoryDefaults category = categoryDefaults.get(code);
        if (category == null) {
            throw new BadRequestException("Unknown product category: " + request.getProductCategoryCode());
        }

        BigDecimal quantity = request.getAnnualQuantity();
        BigDecimal defaultSee = firstNonNull(request.getDefaultSpecificEmbeddedEmissions(), category.defaultSee());
        BigDecimal actualSee = firstNonNull(request.getActualSpecificEmbeddedEmissions(), category.actualSee());
        BigDecimal verificationBam = firstNonNull(request.getVerificationCostBam(), category.verificationCostBam());
        BigDecimal certPrice = firstNonNull(request.getCertificatePriceEur(), certificatePriceEur);

        if (actualSee.compareTo(defaultSee) > 0) {
            log.info("Actual SEE ({}) is higher than default SEE ({}) for {}", actualSee, defaultSee, code);
        }

        BigDecimal defaultCertificates = quantity.multiply(defaultSee).setScale(EMISSION_SCALE, RoundingMode.HALF_UP);
        BigDecimal actualCertificates = quantity.multiply(actualSee).setScale(EMISSION_SCALE, RoundingMode.HALF_UP);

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
                "Measuring actual emissions with Panonia looks cheaper by about %s BAM/year (≈ %s EUR).",
                money(savingsEur.multiply(BAM_PER_EUR)), savingsEur)
                : String.format(
                "Using EU default values looks cheaper by about %s BAM/year (≈ %s EUR) for this volume.",
                money(savingsEur.abs().multiply(BAM_PER_EUR)), savingsEur.abs());

        return CostCalculatorResponse.builder()
                .productCategoryCode(category.code())
                .productCategoryName(category.name())
                .productDescription(request.getProductDescription().trim())
                .annualQuantity(quantity)
                .quantityUnit(category.quantityUnit())
                .defaultSpecificEmbeddedEmissions(defaultSee)
                .actualSpecificEmbeddedEmissions(actualSee)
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
                        "Informative estimate only. Excludes free-allocation adjustment and carbon price already paid abroad. "
                                + "Default SEE figures are indicative sector references with 2026 mark-up; replace them with official EU defaults for your CN code and origin when available. "
                                + "Not a CBAM declaration.")
                .build();
    }

    private static Map<String, CategoryDefaults> buildCategoryDefaults() {
        Map<String, CategoryDefaults> map = new LinkedHashMap<>();
        // Indicative SEE (tCO₂e/t) incl. ~10% 2026 mark-up on defaults; actuals are optimistic efficient-plant references.
        map.put("ALUMINIUM", new CategoryDefaults(
                "ALUMINIUM", "Aluminium", "t",
                bd("4.115"), bd("1.800"), bd("5000"), 10,
                "Default ≈ primary/secondary blend with 2026 mark-up; adjust to your CN + origin."));
        map.put("IRON_AND_STEEL", new CategoryDefaults(
                "IRON_AND_STEEL", "Iron and Steel", "t",
                bd("2.100"), bd("1.200"), bd("6000"), 10,
                "Indicative flat/long steel default vs efficient mill."));
        map.put("CEMENT", new CategoryDefaults(
                "CEMENT", "Cement", "t",
                bd("0.850"), bd("0.650"), bd("4500"), 10,
                "Indicative clinker/cement defaults."));
        map.put("FERTILIZERS", new CategoryDefaults(
                "FERTILIZERS", "Fertilizers", "t",
                bd("2.500"), bd("1.800"), bd("5500"), 1,
                "Fertilisers use a lower default mark-up (1% in 2026)."));
        map.put("HYDROGEN", new CategoryDefaults(
                "HYDROGEN", "Hydrogen", "t",
                bd("10.000"), bd("6.000"), bd("7000"), 10,
                "Indicative grey vs lower-carbon hydrogen."));
        map.put("ELECTRICITY", new CategoryDefaults(
                "ELECTRICITY", "Electricity", "MWh",
                bd("0.700"), bd("0.450"), bd("4000"), 10,
                "Use MWh for quantity; grid-factor style defaults."));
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

    private record CategoryDefaults(
            String code,
            String name,
            String quantityUnit,
            BigDecimal defaultSee,
            BigDecimal actualSee,
            BigDecimal verificationCostBam,
            int markupPercent,
            String notes
    ) {}
}
