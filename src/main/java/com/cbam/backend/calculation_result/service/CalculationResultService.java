package com.cbam.backend.calculation_result.service;

import com.cbam.backend.aluminium2.Aluminium2Sector;
import com.cbam.backend.aluminium2.service.Al2ResultCalculator;
import com.cbam.backend.anode_effect.persistence.entity.AnodeEffectFrequency;
import com.cbam.backend.anode_effect.persistence.entity.AnodeEffectOvervoltage;
import com.cbam.backend.anode_effect.repository.AnodeEffectFrequencyRepository;
import com.cbam.backend.anode_effect.repository.AnodeEffectOvervoltageRepository;
import com.cbam.backend.calculation.persistence.entity.Calculation;
import com.cbam.backend.calculation.service.CalculationService;
import com.cbam.backend.calculation_answer.persistence.entity.CalculationAnswer;
import com.cbam.backend.calculation_answer.repository.CalculationAnswerRepository;
import com.cbam.backend.calculation_formula.persistence.entity.CalculationFormula;
import com.cbam.backend.calculation_formula.persistence.entity.CalculationFormulaInput;
import com.cbam.backend.calculation_formula.repository.CalculationFormulaRepository;
import com.cbam.backend.calculation_result.persistence.entity.CalculationResult;
import com.cbam.backend.calculation_result.persistence.entity.CalculationResultItem;
import com.cbam.backend.calculation_result.repository.CalculationResultRepository;
import com.cbam.backend.cement.CementSector;
import com.cbam.backend.cement.service.CementResultCalculator;
import com.cbam.backend.common.service.AbstractLoggingService;
import com.cbam.backend.emissions.persistence.entity.EmissionFactor;
import com.cbam.backend.emissions.repository.EmissionFactorRepository;
import com.cbam.backend.ironsteel.SteelSector;
import com.cbam.backend.installation.persistence.entity.Installation;
import com.cbam.backend.installation.repository.InstallationRepository;
import com.cbam.backend.ironsteel.service.SteelResultCalculator;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class CalculationResultService extends AbstractLoggingService {

    /**
     * Data year of the aluminium emission factor rows (Defra 2025 fuels, seed post-006; AIB grid rows are
     * looked up for this year and fall back to the latest available). Used ONLY for factor lookups.
     * The report year is the year of the reporting period chosen in PRODUCT_INFO (see computeAndStore).
     */
    private static final int ALUMINIUM_FACTOR_DATA_YEAR = 2025;

    private static final Map<String, String> FUEL_OPTION_TO_EF_NAME = Map.of(
            "COAL", "Coal (electricity generation)",
            "NATURAL_GAS", "Natural gas",
            "FUEL_OIL", "Burning oil",
            "MAZUT", "Fuel oil",
            "BIOMASS", "Wood logs",
            "BIOGAS", "Biogas"
    );

    // ---------------------------------------------------------------
    // UNITS (post-026 / pre-037). Contract with the frontend:
    //   item.unit:  "t CO2e" emissions, "t CO2e/t" specific embedded emissions, "t" mass, "%" shares
    //   result.totalEmissionsUnit: "t CO2e"
    // 1 t = 1000 kg (SI); no regulatory value.
    // ---------------------------------------------------------------
    public static final String UNIT_T_CO2E = "t CO2e";

    /** Nominator the emission_factors rows must have for the "/ 1000" in the post-026 expressions. */
    static final String EF_NOMINATOR_KG_CO2E = "kgCO2e";

    /**
     * Aluminium / generic formulas whose result is t CO2e (expressions as updated by
     * post/content/026; anodes / Söderberg / direct+indirect were already in t).
     * A formula not listed here gets unit NULL and is NOT added to total_emissions.
     */
    private static final Set<String> T_CO2E_FORMULAS = Set.of(
            "FUEL_COMBUSTION_EMISSIONS",
            "ALU_SECONDARY_FUEL_COMBUSTION",
            "ALU_SECONDARY_FUEL_RELATED_COMBUSTION",
            "ALU_PRODUCTS_REMAINING_FUEL_COMBUSTION",
            "ALU_ANODE_PREBAKED_WITH_CARBON",
            "ALU_ANODE_PREBAKED_DEFAULT",
            "ALU_ANODE_SODERBERG_WITH_CARBON",
            "ALU_ANODE_SODERBERG_DEFAULT",
            "ALU_PFC_ANODE_EFFECT_FREQUENCY",
            "ALU_PFC_ANODE_EFFECT_OVERVOLTAGE",
            "ALU_FLUE_GAS_SODA_ASH",
            "ALU_FLUE_GAS_LIMESTONE",
            // other carbonates of IR 2025/2547 Annex II Section G Table 3 (p. 63), post/content/045
            "ALU_FLUE_GAS_MGCO3",
            "ALU_FLUE_GAS_BACO3",
            "ALU_FLUE_GAS_LI2CO3",
            "ALU_FLUE_GAS_K2CO3",
            "ALU_FLUE_GAS_SRCO3",
            "ALU_FLUE_GAS_NAHCO3",
            "ALU_FLUE_GAS_FECO3",
            "ALU_GRID_ELECTRICITY_EMISSIONS",
            "ALU_OWN_PLANT_ELECTRICITY_EMISSIONS",
            "ALU_PPA_ELECTRICITY_EMISSIONS",
            "ALU_PPA_ELECTRICITY_EMISSIONS_NO_EF",
            "ALU_SECONDARY_EMBEDDED_WITH_VALUE",
            "ALU_SECONDARY_EMBEDDED_DEFAULT",
            "ALU_EXTERNAL_EMBEDDED_WITH_VALUE",
            "ALU_EXTERNAL_EMBEDDED_DEFAULT",
            "ALU_EXTERNAL_UNWROUGHT_EMBEDDED_EMISSIONS",
            "ALU_PRECURSOR_EMBEDDED_EMISSIONS",
            "ALU_DIRECT_INDIRECT_SUM"
    );

    /**
     * Units of the iron & steel result items, copied from docs/steel-api-contract.md §4.1
     * ("Item codes" table). Steel calculation logic is not changed; only the label is set.
     */
    private static final Map<String, String> STEEL_OUTPUT_UNITS = Map.ofEntries(
            Map.entry("IS_PROC_DIREM_STAR", "t CO2"),
            Map.entry("IS_PROC_EMH_IMP", "t CO2"),
            Map.entry("IS_PROC_EMH_EXP", "t CO2"),
            Map.entry("IS_PROC_WG_IMP", "t CO2"),
            Map.entry("IS_PROC_WG_EXP", "t CO2"),
            Map.entry("IS_PROC_EMEL_PROD", "t CO2"),
            Map.entry("IS_PROC_ATTR_DIR", "t CO2"),
            Map.entry("IS_PROC_ATTR_INDIR", "t CO2"),
            Map.entry("IS_PROC_AL", "t"),
            Map.entry("IS_PROC_PREC_EE_DIR", "t CO2"),
            Map.entry("IS_PROC_PREC_EE_INDIR", "t CO2"),
            Map.entry("IS_PROC_SEE_DIR", "t CO2e/t"),
            Map.entry("IS_PROC_SEE_INDIR", "t CO2e/t"),
            Map.entry("IS_PROC_SEE_TOTAL", "t CO2e/t"),
            Map.entry("IS_RESULT_SEE_DIR", "t CO2e/t"),
            Map.entry("IS_RESULT_SEE_INDIR", "t CO2e/t"),
            Map.entry("IS_RESULT_SEE_TOTAL", "t CO2e/t"),
            Map.entry("IS_RESULT_EMBEDDED_DIR", UNIT_T_CO2E),
            Map.entry("IS_RESULT_EMBEDDED_INDIR", UNIT_T_CO2E),
            Map.entry("IS_RESULT_EMBEDDED_TOTAL", UNIT_T_CO2E),
            Map.entry("IS_RESULT_DEFAULT_SHARE", "%")
    );

    /**
     * Input units shown in input_snapshot, per question code, as asked in the question
     * label / help text (seeds post-006, post-009, post-024, pre-030). Replaces the old
     * "code contains _QTY -> kg" guess.
     *
     * <p>Units come only from this map, the question code and the emission factor - never from the
     * (translatable) label or help text, so stored snapshot units do not depend on the language or on
     * text edits (post/content/029, 030). The former "text in parentheses of the label/help text"
     * fallback was removed: for the questions it reached it returned no unit or wrong text
     * (e.g. "za AEO metodu dostupne su samo CWPB i SWPB").
     */
    private static final Map<String, String> QUESTION_INPUT_UNITS = Map.ofEntries(
            // electricity (kWh)
            Map.entry("ALU_GRID_CONSUMPTION_AMOUNT", "kWh"),
            Map.entry("ALU_OWN_PLANT_CONSUMPTION_AMOUNT", "kWh"),
            Map.entry("ALU_PPA_EF_CONSUMPTION", "kWh"),
            Map.entry("ALU_PPA_CONSUMPTION_ONLY_AMOUNT", "kWh"),
            Map.entry("ALU_PPA_EF_VALUE", "kgCO2/kWh"),
            // mass in t
            Map.entry("ALU_FLUE_GAS_SODA_ASH_QTY", "t"),
            Map.entry("ALU_FLUE_GAS_LIMESTONE_QTY", "t"),
            Map.entry("ALU_FLUE_GAS_MGCO3_QTY", "t"),
            Map.entry("ALU_FLUE_GAS_BACO3_QTY", "t"),
            Map.entry("ALU_FLUE_GAS_LI2CO3_QTY", "t"),
            Map.entry("ALU_FLUE_GAS_K2CO3_QTY", "t"),
            Map.entry("ALU_FLUE_GAS_SRCO3_QTY", "t"),
            Map.entry("ALU_FLUE_GAS_NAHCO3_QTY", "t"),
            Map.entry("ALU_FLUE_GAS_FECO3_QTY", "t"),
            Map.entry("ALU_FLUE_GAS_QTY", "t"),
            Map.entry("ALU_PRIMARY_AL_QTY", "t"),
            Map.entry("ALU_PRIMARY_AL_QTY_OVERVOLTAGE", "t"),
            Map.entry("ALU_SECONDARY_UNWROUGHT_QTY", "t"),
            Map.entry("ALU_SODERBERG_PASTE_QTY", "t"),
            Map.entry("ALU_ANODES_QTY", "t"),
            // "t scrap per 1 t of unwrought product" (post-009 label)
            Map.entry("ALU_SCRAP_TONNES", "t/t"),
            // mass in kg
            Map.entry("ALU_EXTERNAL_PURCHASED_QTY", "kg"),
            // embedded emissions entered by the user
            Map.entry("ALU_SECONDARY_EMBEDDED_EMISSIONS_VALUE", "kgCO2e/kg"),
            Map.entry("ALU_EXTERNAL_EMBEDDED_VALUE", "kgCO2e/kg"),
            Map.entry("ALU_PRECURSOR_ENTRY", "kgCO2e/kg"),
            Map.entry("ALU_EXTERNAL_UNWROUGHT_ENTRY", "kgCO2e/kg"),
            // user-entered totals
            Map.entry("ALU_TOTAL_DIRECT_EMISSIONS", UNIT_T_CO2E),
            // PFC inputs (IR 2025/2547 Annex II B.7.1 / B.7.2)
            Map.entry("ALU_AEO_VALUE", "mV"),
            Map.entry("ALU_AE_AVG_DURATION", "min"),
            Map.entry("ALU_AE_FREQUENCY", "1/day")
    );

    private static final Set<String> PER_ENTRY_FUEL_FORMULAS = Set.of(
            "FUEL_COMBUSTION_EMISSIONS",
            "ALU_SECONDARY_FUEL_COMBUSTION",
            "ALU_SECONDARY_FUEL_RELATED_COMBUSTION",
            "ALU_PRODUCTS_REMAINING_FUEL_COMBUSTION"
    );

    @Autowired
    private CalculationResultRepository resultRepository;

    @Autowired
    private CalculationFormulaRepository formulaRepository;

    @Autowired
    private CalculationAnswerRepository answerRepository;

    @Autowired
    private EmissionFactorRepository emissionFactorRepository;

    @Autowired
    private AnodeEffectFrequencyRepository aeFreqRepository;

    @Autowired
    private AnodeEffectOvervoltageRepository aeOvervoltageRepository;

    @Autowired
    private CalculationService calculationService;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private SteelResultCalculator steelResultCalculator;

    @Autowired
    private InstallationRepository installationRepository;

    @Autowired
    private CementResultCalculator cementResultCalculator;

    @Autowired
    private Al2ResultCalculator al2ResultCalculator;

    /**
     * Computes all applicable formulas for the given calculation and stores results.
     * Deletes any previous result before recomputing.
     */
    @Transactional
    public CalculationResult computeAndStore(Long calculationId) {
        logStart("CalculationResultService#computeAndStore");
        log.info("Computing results for calculationId={}", calculationId);

        Calculation calculation = calculationService.getById(calculationId);
        String country = calculation.getCompany() != null ? calculation.getCompany().getCountry() : null;

        resultRepository.findByCalculation_Id(calculationId).ifPresent(existing -> {
            log.info("Deleting existing result id={} for calculationId={}", existing.getId(), calculationId);
            resultRepository.delete(existing);
            resultRepository.flush();
        });

        List<CalculationAnswer> allAnswers = answerRepository.findByCalculation_IdOrderByIdAsc(calculationId);
        boolean steel = SteelSector.isSteelCalculation(allAnswers);
        if (steel) {
            return computeSteel(calculation, allAnswers, calculationId);
        }
        // Cement (docs/cement-implementation-spec.md §3.1): computed by CementResultCalculator,
        // never by the aluminium formula loop below; no calculation_formula rows are run.
        if (cementResultCalculator != null && CementSector.isCementCalculation(allAnswers)) {
            return computeCement(calculation, allAnswers, calculationId);
        }
        // Aluminium II (docs/aluminium2-implementation-spec.md §3.1): exact category match, computed by
        // Al2ResultCalculator, never by the aluminium formula loop below; no calculation_formula rows are run.
        if (al2ResultCalculator != null && Aluminium2Sector.isAluminium2Calculation(allAnswers)) {
            return computeAluminium2(calculation, allAnswers, calculationId);
        }
        // Aluminium (and any non-steel) calculation: unchanged behaviour (all active formulas,
        // report year from the reporting period), except that IRON_AND_STEEL-flow (and, defensively, CEMENT-flow;
        // none seeded) formulas are never run.
        int factorYear = ALUMINIUM_FACTOR_DATA_YEAR;
        // Report year = year of the reporting period (CBAM_REPORTING_PERIOD_FROM, else _TO), as for
        // iron & steel and cement. Only if no period can be read, the factor data year is kept as before.
        int reportYear = SteelSector.resolveReportingYear(allAnswers).orElse(ALUMINIUM_FACTOR_DATA_YEAR);
        List<CalculationFormula> formulas = formulaRepository.findByIsActiveTrue().stream()
                        .filter(f -> !SteelSector.FLOW_CODE.equals(f.getFlowCode()))
                        .filter(f -> !CementSector.FLOW_CODE.equals(f.getFlowCode()))
                        .filter(f -> !Aluminium2Sector.FLOW_CODE.equals(f.getFlowCode()))
                        .collect(Collectors.toList());

        log.info("Loaded {} active formulas and {} answers for calculationId={}", formulas.size(), allAnswers.size(), calculationId);

        CalculationResult result = new CalculationResult();
        result.setCalculation(calculation);
        result.setReportYear(reportYear);
        result.setStatus("COMPUTED");

        List<CalculationResultItem> allItems = new ArrayList<>();

        for (CalculationFormula formula : formulas) {
            try {
                List<CalculationResultItem> items = processFormula(formula, calculation, allAnswers, factorYear, country);
                if (!items.isEmpty()) {
                    log.info("Formula {} produced {} result(s)", formula.getCode(), items.size());
                }
                allItems.addAll(items);
            } catch (EmissionFactorUnitException e) {
                // Wrong factor unit: abort instead of storing a result in the wrong unit.
                throw e;
            } catch (Exception e) {
                log.warn("Error processing formula code={}: {}", formula.getCode(), e.getMessage(), e);
            }
        }

        // Sort results in chronological input order. For multi-visit steps (e.g. grid
        // visited 3 times), each entry should appear at the position of its actual answer,
        // not bunched together. Pick one representative question per step (lowest ID) and
        // collect its answers in order; answer N becomes the sort key for entry N.
        Map<String, Long> firstQuestionPerStep = new HashMap<>();
        for (CalculationAnswer a : allAnswers) {
            String sc = a.getQuestion() != null ? a.getQuestion().getStepCode() : null;
            if (sc != null) {
                firstQuestionPerStep.merge(sc, a.getQuestion().getId(), Math::min);
            }
        }
        Map<String, List<Long>> stepEntryAnswerIds = new HashMap<>();
        for (CalculationAnswer a : allAnswers) {
            String sc = a.getQuestion() != null ? a.getQuestion().getStepCode() : null;
            if (sc == null) continue;
            if (a.getQuestion().getId().equals(firstQuestionPerStep.get(sc))) {
                stepEntryAnswerIds.computeIfAbsent(sc, k -> new ArrayList<>()).add(a.getId());
            }
        }
        allItems.sort(Comparator.comparingLong(item -> {
            CalculationFormula f = item.getFormula();
            if (f == null || f.getStepCode() == null) return Long.MAX_VALUE;
            List<Long> entryIds = stepEntryAnswerIds.get(f.getStepCode());
            if (entryIds == null) return Long.MAX_VALUE;
            int entryIdx = item.getEntryIndex() != null ? item.getEntryIndex() : 0;
            return entryIdx < entryIds.size() ? entryIds.get(entryIdx) : Long.MAX_VALUE;
        }));

        // Total = sum of the t CO2e items only (post-026). Items without a known unit are kept
        // for display but never mixed into the total.
        BigDecimal total = BigDecimal.ZERO;
        for (CalculationResultItem item : allItems) {
            if (UNIT_T_CO2E.equals(item.getUnit())) {
                total = total.add(item.getResultValue());
            } else {
                log.warn("Result item formula={} has unit={} and is not added to total_emissions (calculationId={})",
                        item.getFormulaCode(), item.getUnit(), calculationId);
            }
        }

        result.setTotalEmissions(total);
        result = resultRepository.save(result);

        for (CalculationResultItem item : allItems) {
            item.setResult(result);
        }
        result.getItems().addAll(allItems);
        result = resultRepository.save(result);

        log.info("Computed {} result items, total emissions={} for calculationId={}", allItems.size(), total, calculationId);
        logEnd("CalculationResultService#computeAndStore");
        return result;
    }

    /**
     * Iron and steel: result computed by {@link SteelResultCalculator} (spec §6). Only
     * IRON_AND_STEEL-flow formulas may additionally run through the generic loop; their items
     * are informational and not part of total_emissions (= sum of IS_RESULT_EMBEDDED_TOTAL).
     */
    /**
     * Country of the Settings installation selected on IS_GENERAL (IS_INSTALLATION_REF).
     * The installation must belong to the calculation's company; otherwise null is returned
     * and the steel calculator warns IS_W_INSTALLATION_MISSING.
     */
    private String resolveSettingsInstallationCountry(Calculation calculation, List<CalculationAnswer> allAnswers) {
        return resolveInstallationCountry(calculation, SteelResultCalculator.installationRef(allAnswers));
    }

    /** Country of a Settings installation id; null if missing or not owned by the company. */
    private String resolveInstallationCountry(Calculation calculation, Optional<Long> ref) {
        if (ref.isEmpty() || installationRepository == null) {
            return null;
        }
        Optional<Installation> inst = installationRepository.findById(ref.get());
        Long companyId = calculation.getCompany() != null ? calculation.getCompany().getId() : null;
        if (inst.isEmpty() || companyId == null || !companyId.equals(inst.get().getCompanyId())) {
            log.warn("CalculationId={} references installation id={} that is missing or not owned by companyId={}",
                    calculation.getId(), ref.get(), companyId);
            return null;
        }
        return inst.get().getCountry();
    }

    private CalculationResult computeSteel(Calculation calculation, List<CalculationAnswer> allAnswers,
            Long calculationId) {
        SteelResultCalculator.Outcome outcome =
                steelResultCalculator.compute(allAnswers, resolveSettingsInstallationCountry(calculation, allAnswers));
        CalculationResult result = new CalculationResult();
        result.setCalculation(calculation);
        result.setReportYear(outcome.reportYear() != null ? outcome.reportYear() : 0);
        boolean periodError = outcome.warnings().stream()
                .anyMatch(w -> "IS_E_PERIOD".equals(w.get("code")));
        result.setStatus(outcome.reportYear() == null || periodError ? "ERROR" : "COMPUTED");
        List<CalculationResultItem> allItems = new ArrayList<>(outcome.items());
        // Label only (docs/steel-api-contract.md §4.1); values and total are untouched.
        for (CalculationResultItem item : allItems) {
            if (item.getUnit() == null && item.getOutputCode() != null) {
                item.setUnit(STEEL_OUTPUT_UNITS.get(item.getOutputCode()));
            }
        }
        String country = calculation.getCompany() != null ? calculation.getCompany().getCountry() : null;
        for (CalculationFormula formula : formulaRepository.findByFlowCodeAndIsActiveTrue(SteelSector.FLOW_CODE)) {
            try {
                allItems.addAll(processFormula(formula, calculation, allAnswers, result.getReportYear(), country));
            } catch (Exception e) {
                log.warn("Error processing steel formula code={}: {}", formula.getCode(), e.getMessage(), e);
            }
        }
        result.setTotalEmissions(outcome.totalEmissions());
        try {
            result.setWarningsJson(objectMapper.writeValueAsString(outcome.warnings()));
        } catch (Exception e) {
            result.setWarningsJson("[]");
        }
        result = resultRepository.save(result);
        for (CalculationResultItem item : allItems) {
            item.setResult(result);
        }
        result.getItems().addAll(allItems);
        result = resultRepository.save(result);
        log.info("Computed steel result: {} items, {} warnings, total={} for calculationId={}",
                allItems.size(), outcome.warnings().size(), outcome.totalEmissions(), calculationId);
        logEnd("CalculationResultService#computeAndStore");
        return result;
    }

    /**
     * Cement: result computed by {@link CementResultCalculator} (cement spec §3). total_emissions =
     * sum of CE_RESULT_EMBEDDED_TOTAL; report_year = Y_rep (actual) or Y_imp (default); item units
     * are set by the calculator.
     */
    private CalculationResult computeCement(Calculation calculation, List<CalculationAnswer> allAnswers,
            Long calculationId) {
        CementResultCalculator.Outcome outcome = cementResultCalculator.compute(allAnswers,
                resolveInstallationCountry(calculation, CementResultCalculator.installationRef(allAnswers)));
        CalculationResult result = new CalculationResult();
        result.setCalculation(calculation);
        result.setReportYear(outcome.reportYear() != null ? outcome.reportYear() : 0);
        boolean periodError = outcome.warnings().stream()
                .anyMatch(w -> "CE_E_PERIOD".equals(w.get("code")));
        result.setStatus(outcome.reportYear() == null || periodError ? "ERROR" : "COMPUTED");
        result.setTotalEmissions(outcome.totalEmissions());
        try {
            result.setWarningsJson(objectMapper.writeValueAsString(outcome.warnings()));
        } catch (Exception e) {
            result.setWarningsJson("[]");
        }
        result = resultRepository.save(result);
        List<CalculationResultItem> allItems = new ArrayList<>(outcome.items());
        for (CalculationResultItem item : allItems) {
            item.setResult(result);
        }
        result.getItems().addAll(allItems);
        result = resultRepository.save(result);
        log.info("Computed cement result: {} items, {} warnings, total={} for calculationId={}",
                allItems.size(), outcome.warnings().size(), outcome.totalEmissions(), calculationId);
        logEnd("CalculationResultService#computeAndStore");
        return result;
    }

    /**
     * Aluminium II: result computed by {@link Al2ResultCalculator} (spec §3). total_emissions = sum of
     * AL2_RESULT_EMBEDDED_DIR (t CO2e); report_year = Y_rep (actual) or Y_imp (default); item units are
     * set by the calculator.
     */
    private CalculationResult computeAluminium2(Calculation calculation, List<CalculationAnswer> allAnswers,
            Long calculationId) {
        Al2ResultCalculator.Outcome outcome = al2ResultCalculator.compute(allAnswers,
                resolveInstallationCountry(calculation, Al2ResultCalculator.installationRef(allAnswers)));
        CalculationResult result = new CalculationResult();
        result.setCalculation(calculation);
        result.setReportYear(outcome.reportYear() != null ? outcome.reportYear() : 0);
        boolean periodError = outcome.warnings().stream()
                .anyMatch(w -> "AL2_E_PERIOD".equals(w.get("code")));
        result.setStatus(outcome.reportYear() == null || periodError ? "ERROR" : "COMPUTED");
        result.setTotalEmissions(outcome.totalEmissions());
        try {
            result.setWarningsJson(objectMapper.writeValueAsString(outcome.warnings()));
        } catch (Exception e) {
            result.setWarningsJson("[]");
        }
        result = resultRepository.save(result);
        List<CalculationResultItem> allItems = new ArrayList<>(outcome.items());
        for (CalculationResultItem item : allItems) {
            item.setResult(result);
        }
        result.getItems().addAll(allItems);
        result = resultRepository.save(result);
        log.info("Computed Aluminium II result: {} items, {} warnings, total={} for calculationId={}",
                allItems.size(), outcome.warnings().size(), outcome.totalEmissions(), calculationId);
        logEnd("CalculationResultService#computeAndStore");
        return result;
    }

    private List<CalculationResultItem> processFormula(
            CalculationFormula formula,
            Calculation calculation,
            List<CalculationAnswer> allAnswers,
            int reportYear,
            String country) {

        if (PER_ENTRY_FUEL_FORMULAS.contains(formula.getCode())) {
            return processPerEntryFuelFormula(formula, calculation, allAnswers, reportYear);
        }

        if ("ALU_PRECURSOR_EMBEDDED_EMISSIONS".equals(formula.getCode())) {
            return processPrecursorFormula(formula, calculation, allAnswers);
        }

        if ("ALU_EXTERNAL_UNWROUGHT_EMBEDDED_EMISSIONS".equals(formula.getCode())) {
            return processExternalUnwroughtFormula(formula, calculation, allAnswers);
        }

        if ("ALU_OWN_PLANT_ELECTRICITY_EMISSIONS".equals(formula.getCode())) {
            return processOwnPlantFormula(formula, calculation, allAnswers, reportYear);
        }

        // Gate conditional formula pairs: only run the variant that matches the user's selection
        if (!shouldRunConditionalFormula(formula.getCode(), allAnswers)) {
            log.debug("Skipping conditional formula {} (selection does not match)", formula.getCode());
            return Collections.emptyList();
        }

        return processStandardFormula(formula, calculation, allAnswers, reportYear, country);
    }

    // ---------------------------------------------------------------
    // STANDARD FORMULA (has formula_input rows, resolved from answers)
    // Entry-aware: when a step is visited multiple times (e.g. BOTH
    // path visits GRID 3x), each visit's answers produce a separate
    // result item.
    // ---------------------------------------------------------------
    private List<CalculationResultItem> processStandardFormula(
            CalculationFormula formula,
            Calculation calculation,
            List<CalculationAnswer> allAnswers,
            int reportYear,
            String country) {

        List<CalculationFormulaInput> inputs = formula.getInputs();
        if (inputs == null || inputs.isEmpty()) {
            log.debug("Formula {} has no inputs, skipping", formula.getCode());
            return Collections.emptyList();
        }

        Set<String> passCodes = getPassCodesForFormula(formula, allAnswers);
        log.debug("Formula {} step={} passCodes={} inputCount={}", formula.getCode(), formula.getStepCode(), passCodes, inputs.size());
        List<CalculationResultItem> items = new ArrayList<>();

        for (String passCode : passCodes) {
            int entryCount = determineEntryCount(formula, inputs, allAnswers, passCode);

            for (int entryIdx = 0; entryIdx < entryCount; entryIdx++) {
                if (!shouldRunForEntry(formula.getCode(), allAnswers, passCode, entryIdx)) {
                    log.debug("Formula {} entry {} skipped by per-entry conditional check", formula.getCode(), entryIdx);
                    continue;
                }

                Map<String, BigDecimal> variables = new LinkedHashMap<>();
                Map<String, String> variableUnits = new LinkedHashMap<>();
                boolean allResolved = true;

                for (CalculationFormulaInput input : inputs) {
                    BigDecimal value = resolveStandardVariable(
                            input, formula, calculation, allAnswers, passCode, entryIdx, reportYear, country, variableUnits);
                    if (value == null) {
                        log.debug("Formula {} variable {} could not be resolved (passCode={}, entryIdx={}, questionId={})",
                                formula.getCode(), input.getVariableName(), passCode, entryIdx,
                                input.getQuestion() != null ? input.getQuestion().getId() : "null");
                        allResolved = false;
                        break;
                    }
                    variables.put(input.getVariableName(), value);
                }

                if (!allResolved || variables.isEmpty()) {
                    log.debug("Formula {} skipped: allResolved={} variables={}", formula.getCode(), allResolved, variables.keySet());
                    continue;
                }

                if (isCountryBasedFormula(formula.getCode()) && !variables.containsKey("EF_VALUE")) {
                    EmissionFactor countryEf = resolveCountryBasedEF(country, reportYear);
                    BigDecimal efValue = efValueOf(countryEf);
                    if (efValue == null) {
                        log.debug("Formula {} skipped: country-based EF_VALUE could not be resolved (country={}, year={})",
                                formula.getCode(), country, reportYear);
                        continue;
                    }
                    requireKgCo2eNominator(countryEf, formula.getCode());
                    variables.put("EF_VALUE", efValue);
                    putUnit(variableUnits, "EF_VALUE", buildEmissionFactorUnit(countryEf));
                }

                BigDecimal result = ExpressionEvaluator.evaluate(formula.getExpression(), variables);
                if (result == null) {
                    log.debug("Formula {} expression evaluation returned null: expr={} vars={}", formula.getCode(), formula.getExpression(), variables);
                    continue;
                }

                CalculationResultItem item = buildItem(formula, passCode, entryCount > 1 ? entryIdx : null, variables, variableUnits, result);
                items.add(item);
            }
        }

        return items;
    }

    private BigDecimal resolveStandardVariable(
            CalculationFormulaInput input,
            CalculationFormula formula,
            Calculation calculation,
            List<CalculationAnswer> allAnswers,
            String passCode,
            int entryIdx,
            int reportYear,
            String country,
            Map<String, String> variableUnits) {

        String varName = input.getVariableName();
        Long questionId = input.getQuestion().getId();
        String questionStepCode = input.getQuestion().getStepCode();
        String formulaStepCode = formula.getStepCode();
        boolean useEntryIndex = formulaStepCode != null && formulaStepCode.equals(questionStepCode);

        // -- Anode effect frequency lookups --
        if ("ALU_PFC_ANODE_EFFECT_FREQUENCY".equals(formula.getCode())
                && ("SEF_CF4".equals(varName) || "FC2F6".equals(varName))) {
            return resolveAnodeEffectFrequency(varName, questionId, calculation.getId(), allAnswers, passCode, useEntryIndex ? entryIdx : 0);
        }

        // -- Anode effect overvoltage lookups --
        if ("ALU_PFC_ANODE_EFFECT_OVERVOLTAGE".equals(formula.getCode())
                && ("SEF_CF4".equals(varName) || "FC2F6".equals(varName))) {
            return resolveAnodeEffectOvervoltage(varName, questionId, calculation.getId(), allAnswers, passCode, useEntryIndex ? entryIdx : 0);
        }

        // -- Country-based EF (handled at processStandardFormula level after inputs loop) --
        if ("EF_VALUE".equals(varName) && isCountryBasedFormula(formula.getCode())) {
            EmissionFactor countryEf = resolveCountryBasedEF(country, reportYear);
            BigDecimal efValue = efValueOf(countryEf);
            if (efValue != null) {
                requireKgCo2eNominator(countryEf, formula.getCode());
                putUnit(variableUnits, "EF_VALUE", buildEmissionFactorUnit(countryEf));
            }
            return efValue;
        }

        // -- Default: entry-indexed for questions on the formula's step,
        //    last-answer for questions on other steps --
        CalculationAnswer answer;
        if (useEntryIndex) {
            answer = findAnswerByIndex(allAnswers, questionId, passCode, entryIdx);
        } else {
            answer = findAnswer(allAnswers, calculation.getId(), questionId, passCode);
        }
        if (answer == null) {
            log.debug("No answer found for questionId={} passCode={} entryIdx={} (formula={} var={})",
                    questionId, passCode, entryIdx, formula.getCode(), varName);
            return null;
        }
        String unit = resolveUnitFromAnswer(answer, varName);
        if (unit != null && !unit.isBlank()) {
            variableUnits.put(varName, unit);
        }
        return parseAnswerValue(answer);
    }

    private boolean isCountryBasedFormula(String code) {
        return "ALU_GRID_ELECTRICITY_EMISSIONS".equals(code)
                || "ALU_PPA_ELECTRICITY_EMISSIONS_NO_EF".equals(code);
    }

    /**
     * Global gate: returns true if this formula should be considered at all.
     * For multi-visit formulas (flue gas, anodes, Söderberg), uses ANY-match
     * so the formula is not globally skipped when at least one visit qualifies.
     * Fine-grained per-entry filtering happens in {@link #shouldRunForEntry}.
     */
    private boolean shouldRunConditionalFormula(String formulaCode, List<CalculationAnswer> allAnswers) {
        switch (formulaCode) {
            // Flue gas (ALU_FLUE_GAS_SODA_ASH / ALU_FLUE_GAS_LIMESTONE): no gate. Since post-024 each
            // formula reads its own quantity question (ALU_FLUE_GAS_SODA_ASH_QTY / _LIMESTONE_QTY),
            // which is answered only when that carbonate is ticked, so one result per quantity row.
            // Both carbonates may be entered for the same process (IR 2025/2547 Annex II B.9.1.1).

            // Pre-baked anodes: allow if ANY visit matches
            case "ALU_ANODE_PREBAKED_WITH_CARBON":
                return hasAnyAnswerWithCode(allAnswers, "ALU_HAS_CARBON_PERCENT", "YES");
            case "ALU_ANODE_PREBAKED_DEFAULT":
                return hasAnyAnswerWithCode(allAnswers, "ALU_HAS_CARBON_PERCENT", "NO");

            // Söderberg anodes: allow if ANY visit matches
            case "ALU_ANODE_SODERBERG_WITH_CARBON":
                return hasAnyAnswerWithCode(allAnswers, "ALU_SODERBERG_HAS_CARBON_PERCENT", "YES");
            case "ALU_ANODE_SODERBERG_DEFAULT":
                return hasAnyAnswerWithCode(allAnswers, "ALU_SODERBERG_HAS_CARBON_PERCENT", "NO");

            // Secondary aluminium embedded: single-visit step, first-answer check is fine
            case "ALU_SECONDARY_EMBEDDED_WITH_VALUE":
                return "YES".equals(getAnswerOptionCode(allAnswers, "ALU_SECONDARY_EMBEDDED_EMISSIONS"));
            case "ALU_SECONDARY_EMBEDDED_DEFAULT":
                return "NO".equals(getAnswerOptionCode(allAnswers, "ALU_SECONDARY_EMBEDDED_EMISSIONS"));

            // External suppliers embedded: legacy yes/no step (superseded by repeatable entry rows)
            case "ALU_EXTERNAL_EMBEDDED_WITH_VALUE":
                return !hasExternalUnwroughtEntries(allAnswers)
                    && ("YES".equals(getAnswerOptionCode(allAnswers, "ALU_EXTERNAL_EMBEDDED_DATA"))
                        || "YES".equals(getAnswerOptionCode(allAnswers, "ALU_OWN_EMBEDDED_EMISSIONS")));
            case "ALU_EXTERNAL_EMBEDDED_DEFAULT":
                return !hasExternalUnwroughtEntries(allAnswers)
                    && "NO".equals(getAnswerOptionCode(allAnswers, "ALU_EXTERNAL_EMBEDDED_DATA"));

            default:
                return true;
        }
    }

    /**
     * Per-entry gate for multi-visit conditional formulas.
     * Checks the entry-specific answer (e.g., was THIS visit's carbon-percent answer YES?).
     * Flue gas formulas are not listed: they are not paired by index with ALU_FLUE_GAS_TREATMENT
     * (each has its own quantity question since post-024).
     */
    private boolean shouldRunForEntry(String formulaCode, List<CalculationAnswer> allAnswers,
            String passCode, int entryIdx) {
        switch (formulaCode) {
            case "ALU_ANODE_PREBAKED_WITH_CARBON":
                return checkEntryOptionCode(allAnswers, "ALU_HAS_CARBON_PERCENT", passCode, entryIdx, "YES");
            case "ALU_ANODE_PREBAKED_DEFAULT":
                return checkEntryOptionCode(allAnswers, "ALU_HAS_CARBON_PERCENT", passCode, entryIdx, "NO");
            case "ALU_ANODE_SODERBERG_WITH_CARBON":
                return checkEntryOptionCode(allAnswers, "ALU_SODERBERG_HAS_CARBON_PERCENT", passCode, entryIdx, "YES");
            case "ALU_ANODE_SODERBERG_DEFAULT":
                return checkEntryOptionCode(allAnswers, "ALU_SODERBERG_HAS_CARBON_PERCENT", passCode, entryIdx, "NO");
            default:
                return true;
        }
    }

    private boolean checkEntryOptionCode(List<CalculationAnswer> allAnswers, String questionCode,
            String passCode, int entryIdx, String expectedCode) {
        List<CalculationAnswer> matches = allAnswers.stream()
                .filter(a -> a.getQuestion() != null && questionCode.equals(a.getQuestion().getCode()))
                .filter(a -> passCode == null ? a.getPassCode() == null : passCode.equals(a.getPassCode()))
                .collect(Collectors.toList());
        if (matches.isEmpty() || entryIdx >= matches.size()) return false;
        return expectedCode.equals(matches.get(entryIdx).getValueText());
    }

    private boolean hasAnyAnswerWithCode(List<CalculationAnswer> allAnswers, String questionCode, String expectedCode) {
        return allAnswers.stream()
                .filter(a -> a.getQuestion() != null && questionCode.equals(a.getQuestion().getCode()))
                .anyMatch(a -> expectedCode.equals(a.getValueText()));
    }

    private String getAnswerOptionCode(List<CalculationAnswer> allAnswers, String questionCode) {
        return allAnswers.stream()
                .filter(a -> a.getQuestion() != null && questionCode.equals(a.getQuestion().getCode()))
                .findFirst()
                .map(CalculationAnswer::getValueText)
                .orElse(null);
    }

    private boolean hasExternalUnwroughtEntries(List<CalculationAnswer> allAnswers) {
        return allAnswers.stream()
                .anyMatch(a -> a.getQuestion() != null
                        && "ALU_EXTERNAL_UNWROUGHT_ENTRY".equals(a.getQuestion().getCode()));
    }

    // ---------------------------------------------------------------
    // PER-ENTRY FUEL FORMULA (no formula_input, per answer on step)
    // ---------------------------------------------------------------
    private List<CalculationResultItem> processPerEntryFuelFormula(
            CalculationFormula formula,
            Calculation calculation,
            List<CalculationAnswer> allAnswers,
            int reportYear) {

        String stepCode = formula.getStepCode();
        if (stepCode == null) return Collections.emptyList();

        List<CalculationAnswer> stepAnswers = allAnswers.stream()
                .filter(a -> a.getQuestion() != null && stepCode.equals(a.getQuestion().getStepCode()))
                .toList();

        if (stepAnswers.isEmpty()) {
            log.debug("Per-entry fuel formula {} has no answers on step={}", formula.getCode(), stepCode);
            return Collections.emptyList();
        }

        List<CalculationResultItem> items = new ArrayList<>();
        int entryIndex = 0;

        for (CalculationAnswer answer : stepAnswers) {
            BigDecimal qty = parseAnswerValue(answer);
            if (qty == null) continue;

            BigDecimal efValue = resolveEmissionFactorValue(answer);
            if (efValue == null) {
                log.debug("Per-entry fuel formula {}: no EF for answerId={}", formula.getCode(), answer.getId());
                continue;
            }
            requireKgCo2eNominator(answer.getEmissionFactor(), formula.getCode());

            Map<String, BigDecimal> variables = new LinkedHashMap<>();
            Map<String, String> variableUnits = new LinkedHashMap<>();
            variables.put("QTY", qty);
            variables.put("EF_VALUE", efValue);
            String qtyUnit = resolveUnitFromAnswer(answer, "QTY");
            String efUnit = resolveUnitFromAnswer(answer, "EF_VALUE");
            if (qtyUnit != null && !qtyUnit.isBlank()) variableUnits.put("QTY", qtyUnit);
            if (efUnit != null && !efUnit.isBlank()) variableUnits.put("EF_VALUE", efUnit);

            BigDecimal result = ExpressionEvaluator.evaluate(formula.getExpression(), variables);
            if (result == null) continue;

            CalculationResultItem item = buildItem(formula, answer.getPassCode(), entryIndex, variables, variableUnits, result);
            items.add(item);
            entryIndex++;
        }

        return items;
    }

    // ---------------------------------------------------------------
    // OWN POWER PLANT FORMULA (special: fuel type → EF name mapping)
    // ---------------------------------------------------------------
    private List<CalculationResultItem> processOwnPlantFormula(
            CalculationFormula formula,
            Calculation calculation,
            List<CalculationAnswer> allAnswers,
            int reportYear) {

        List<CalculationFormulaInput> inputs = formula.getInputs();
        if (inputs == null || inputs.size() < 2) return Collections.emptyList();

        CalculationFormulaInput qtyInput = inputs.stream()
                .filter(i -> "QTY".equals(i.getVariableName()))
                .findFirst().orElse(null);
        CalculationFormulaInput efInput = inputs.stream()
                .filter(i -> "EF_VALUE".equals(i.getVariableName()))
                .findFirst().orElse(null);

        if (qtyInput == null || efInput == null) return Collections.emptyList();

        Set<String> passCodes = getPassCodesForFormula(formula, allAnswers);
        List<CalculationResultItem> items = new ArrayList<>();

        for (String passCode : passCodes) {
            List<CalculationAnswer> qtyAnswers = findAllAnswers(allAnswers, qtyInput.getQuestion().getId(), passCode);
            List<CalculationAnswer> fuelTypeAnswers = findAllAnswers(allAnswers, efInput.getQuestion().getId(), passCode);
            int entryCount = Math.max(qtyAnswers.size(), 1);

            for (int i = 0; i < entryCount; i++) {
                CalculationAnswer qtyAnswer = i < qtyAnswers.size() ? qtyAnswers.get(i) : null;
                CalculationAnswer fuelTypeAnswer = i < fuelTypeAnswers.size() ? fuelTypeAnswers.get(i)
                        : (!fuelTypeAnswers.isEmpty() ? fuelTypeAnswers.get(fuelTypeAnswers.size() - 1) : null);

                if (qtyAnswer == null || fuelTypeAnswer == null) continue;

                BigDecimal qty = parseAnswerValue(qtyAnswer);
                if (qty == null) continue;

                String optionCode = fuelTypeAnswer.getValueText();
                if (optionCode == null) continue;

                if ("RENEWABLES".equals(optionCode)) {
                    Map<String, BigDecimal> variables = Map.of("QTY", qty, "EF_VALUE", BigDecimal.ZERO);
                    Map<String, String> variableUnits = Map.of("QTY", "kWh", "EF_VALUE", "kgCO2e/kWh");
                    CalculationResultItem item = buildItem(formula, passCode, entryCount > 1 ? i : null, variables, variableUnits, BigDecimal.ZERO);
                    items.add(item);
                    continue;
                }

                String efName = FUEL_OPTION_TO_EF_NAME.get(optionCode);
                if (efName == null) {
                    log.warn("Unknown fuel option code '{}' for own-plant formula", optionCode);
                    continue;
                }

                Optional<EmissionFactor> efOpt = emissionFactorRepository.findByFuelNameAndYear(efName, reportYear);
                if (efOpt.isEmpty()) {
                    log.warn("No emission factor found for fuel='{}' year={}", efName, reportYear);
                    continue;
                }

                BigDecimal efValue = efOpt.get().getEmissionFactorValue() != null
                        ? efOpt.get().getEmissionFactorValue().getValue()
                        : null;
                if (efValue == null) continue;
                requireKgCo2eNominator(efOpt.get(), formula.getCode());

                Map<String, BigDecimal> variables = new LinkedHashMap<>();
                Map<String, String> variableUnits = new LinkedHashMap<>();
                variables.put("QTY", qty);
                variables.put("EF_VALUE", efValue);
                variableUnits.put("QTY", "kWh");
                String efUnit = buildEmissionFactorUnit(efOpt.get());
                if (efUnit != null) variableUnits.put("EF_VALUE", efUnit);

                BigDecimal result = ExpressionEvaluator.evaluate(formula.getExpression(), variables);
                if (result == null) continue;

                CalculationResultItem item = buildItem(formula, passCode, entryCount > 1 ? i : null, variables, variableUnits, result);
                items.add(item);
            }
        }

        return items;
    }

    // ---------------------------------------------------------------
    // PRECURSOR FORMULA (JSON parsing from answer value_text)
    // ---------------------------------------------------------------
    private List<CalculationResultItem> processPrecursorFormula(
            CalculationFormula formula,
            Calculation calculation,
            List<CalculationAnswer> allAnswers) {

        List<CalculationAnswer> entryAnswers = allAnswers.stream()
                .filter(a -> a.getQuestion() != null
                        && "ALU_PRECURSOR_ENTRY".equals(a.getQuestion().getCode()))
                .toList();

        if (entryAnswers.isEmpty()) return Collections.emptyList();

        List<CalculationResultItem> items = new ArrayList<>();
        int entryIndex = 0;
        // Existing default (kgCO2e/kg). NOT found in docs/cbam-sources: see OPEN_QUESTIONS.md
        // "Aluminium / unsourced constants". Unit handling: expression (post-026) is
        // {QTY} [kg] * {EMBEDDED_EF} [kgCO2e/kg] / 1000 = t CO2e.
        BigDecimal defaultEmbeddedEf = new BigDecimal("10.49");

        for (CalculationAnswer answer : entryAnswers) {
            String json = answer.getValueText();
            if (json == null || json.isBlank()) continue;

            try {
                JsonNode node = objectMapper.readTree(json);
                BigDecimal qty = parseBigDecimal(node.has("kolicina") ? node.get("kolicina").asText() : null);
                if (qty == null) continue;

                String emisijePoznate = node.has("emisije_poznate") ? node.get("emisije_poznate").asText() : null;
                BigDecimal embeddedEf;
                if ("YES".equalsIgnoreCase(emisijePoznate)) {
                    embeddedEf = parseBigDecimal(
                            node.has("ugradjene_emisije") ? node.get("ugradjene_emisije").asText() : null);
                } else if (emisijePoznate == null || emisijePoznate.isBlank()) {
                    embeddedEf = parseBigDecimal(
                            node.has("ugradjene_emisije") ? node.get("ugradjene_emisije").asText() : null);
                } else {
                    embeddedEf = defaultEmbeddedEf;
                }

                if (embeddedEf == null) continue;

                Map<String, BigDecimal> variables = new LinkedHashMap<>();
                Map<String, String> variableUnits = new LinkedHashMap<>();
                variables.put("QTY", qty);
                variables.put("EMBEDDED_EF", embeddedEf);
                variableUnits.put("QTY", "kg");
                variableUnits.put("EMBEDDED_EF", "kgCO2e/kg");

                BigDecimal result = ExpressionEvaluator.evaluate(formula.getExpression(), variables);
                if (result == null) continue;

                CalculationResultItem item = buildItem(formula, answer.getPassCode(), entryIndex, variables, variableUnits, result);
                items.add(item);
                entryIndex++;
            } catch (Exception e) {
                log.warn("Failed to parse precursor JSON for answerId={}: {}", answer.getId(), e.getMessage());
            }
        }

        return items;
    }

    // ---------------------------------------------------------------
    // EXTERNAL UNWROUGHT (JSON per row, optional embedded EF)
    // ---------------------------------------------------------------
    private List<CalculationResultItem> processExternalUnwroughtFormula(
            CalculationFormula formula,
            Calculation calculation,
            List<CalculationAnswer> allAnswers) {

        List<CalculationAnswer> entryAnswers = allAnswers.stream()
                .filter(a -> a.getQuestion() != null
                        && "ALU_EXTERNAL_UNWROUGHT_ENTRY".equals(a.getQuestion().getCode()))
                .toList();

        if (entryAnswers.isEmpty()) {
            return Collections.emptyList();
        }

        List<CalculationResultItem> items = new ArrayList<>();
        int entryIndex = 0;
        // Existing default (kgCO2e/kg) for non-EU rows without known emissions. NOT found in
        // docs/cbam-sources: see OPEN_QUESTIONS.md "Aluminium / unsourced constants".
        // Expression (post-026): kg * kgCO2e/kg / 1000 = t CO2e.
        BigDecimal defaultEmbeddedEf = new BigDecimal("10.49");

        for (CalculationAnswer answer : entryAnswers) {
            String json = answer.getValueText();
            if (json == null || json.isBlank()) {
                continue;
            }

            try {
                JsonNode node = objectMapper.readTree(json);
                BigDecimal qty = parseBigDecimal(node.has("kolicina") ? node.get("kolicina").asText() : null);
                if (qty == null) {
                    continue;
                }

                String clanicaEu = node.has("clanica_eu") ? node.get("clanica_eu").asText() : null;
                String drzava = node.has("drzava") ? node.get("drzava").asText() : null;
                String emisijePoznate = node.has("emisije_poznate") ? node.get("emisije_poznate").asText() : null;
                BigDecimal embeddedEf;
                if (isZeroEmbeddedOrigin(clanicaEu, drzava)) {
                    // IR (EU) 2025/2547 Annex III, point B (p. 72): a precursor originating in the Union
                    // or in a country / territory of Annex III point 1 to Reg. (EU) 2023/956 counts as zero.
                    embeddedEf = BigDecimal.ZERO;
                } else if ("YES".equalsIgnoreCase(emisijePoznate)) {
                    embeddedEf = parseBigDecimal(
                            node.has("ugradjene_emisije") ? node.get("ugradjene_emisije").asText() : null);
                } else {
                    embeddedEf = defaultEmbeddedEf;
                }

                if (embeddedEf == null) {
                    continue;
                }

                Map<String, BigDecimal> variables = new LinkedHashMap<>();
                Map<String, String> variableUnits = new LinkedHashMap<>();
                variables.put("QTY", qty);
                variables.put("EMBEDDED_EF", embeddedEf);
                variableUnits.put("QTY", "kg");
                variableUnits.put("EMBEDDED_EF", "kgCO2e/kg");

                BigDecimal result = ExpressionEvaluator.evaluate(formula.getExpression(), variables);
                if (result == null) {
                    continue;
                }

                CalculationResultItem item = buildItem(
                        formula, answer.getPassCode(), entryIndex, variables, variableUnits, result);
                items.add(item);
                entryIndex++;
            } catch (Exception e) {
                log.warn("Failed to parse external unwrought JSON for answerId={}: {}",
                        answer.getId(), e.getMessage());
            }
        }

        return items;
    }

    /**
     * Countries and territories of Annex III, point 1 to Reg. (EU) 2023/956 (consolidated
     * 20.10.2025, Annex III): CBAM does not apply to goods originating there. Names as stored in
     * the countries table (pre/032) and as printed in the Annex.
     */
    static final Set<String> ANNEX_III_POINT_1_ORIGINS = Set.of(
            "iceland", "liechtenstein", "norway", "switzerland",
            "büsingen", "busingen", "heligoland", "livigno", "ceuta", "melilla");

    /**
     * IR (EU) 2025/2547 Annex III, point B (p. 72): "If a precursor i originates in the Union or in
     * one of the countries or territories exempted pursuant to point 1 of Annex III to Regulation
     * (EU) 2023/956 the specific direct or indirect embedded emissions of that precursor shall be
     * counted as zero."
     */
    static boolean isZeroEmbeddedOrigin(String clanicaEu, String country) {
        if ("EU_MEMBER".equalsIgnoreCase(clanicaEu)) {
            return true;
        }
        return country != null && ANNEX_III_POINT_1_ORIGINS.contains(country.trim().toLowerCase(java.util.Locale.ROOT));
    }

    // ---------------------------------------------------------------
    // ANODE EFFECT LOOKUPS
    // ---------------------------------------------------------------
    private BigDecimal resolveAnodeEffectFrequency(
            String varName, Long questionId, Long calculationId,
            List<CalculationAnswer> allAnswers, String passCode, int entryIdx) {

        CalculationAnswer techAnswer = findAnswerByIndex(allAnswers, questionId, passCode, entryIdx);
        if (techAnswer == null) {
            log.debug("Anode effect frequency: no answer for questionId={} passCode={} entryIdx={}", questionId, passCode, entryIdx);
            return null;
        }

        String techCode = techAnswer.getValueText();
        if (techCode == null) {
            log.debug("Anode effect frequency: answer has null valueText for questionId={}", questionId);
            return null;
        }

        Optional<AnodeEffectFrequency> aeOpt = aeFreqRepository.findByTechnologyCode(techCode);
        if (aeOpt.isEmpty()) {
            log.warn("No anode_effect_frequency found for technology_code='{}'", techCode);
            return null;
        }

        BigDecimal val = "SEF_CF4".equals(varName) ? aeOpt.get().getSefCf4() : aeOpt.get().getFc2f6();
        log.debug("Anode effect frequency lookup: tech={} var={} value={}", techCode, varName, val);
        return val;
    }

    private BigDecimal resolveAnodeEffectOvervoltage(
            String varName, Long questionId, Long calculationId,
            List<CalculationAnswer> allAnswers, String passCode, int entryIdx) {

        CalculationAnswer techAnswer = findAnswerByIndex(allAnswers, questionId, passCode, entryIdx);
        if (techAnswer == null) return null;

        String techCode = techAnswer.getValueText();
        if (techCode == null) return null;

        Optional<AnodeEffectOvervoltage> aeOpt = aeOvervoltageRepository.findByTechnologyCode(techCode);
        if (aeOpt.isEmpty()) {
            log.warn("No anode_effect_overvoltage found for technology_code='{}'", techCode);
            return null;
        }

        return "SEF_CF4".equals(varName) ? aeOpt.get().getSefCf4() : aeOpt.get().getFc2f6();
    }

    // ---------------------------------------------------------------
    // COUNTRY-BASED EF (grid / PPA no-EF)
    // ---------------------------------------------------------------
    private EmissionFactor resolveCountryBasedEF(String country, int reportYear) {
        if (country == null || country.isBlank()) {
            log.warn("No company country set — cannot resolve grid emission factor");
            return null;
        }

        // Try exact year first, then fall back to latest available year
        List<EmissionFactor> efs = emissionFactorRepository.findByCountryAndYear(country, reportYear);
        if (efs.isEmpty()) {
            log.debug("No grid EF found for country='{}' year={}, trying latest available", country, reportYear);
            efs = emissionFactorRepository.findByCountryLatest(country);
        }
        if (efs.isEmpty()) {
            log.warn("No grid EF found for country='{}' (any year)", country);
            return null;
        }

        EmissionFactor ef = efs.get(0);
        log.debug("Country-based EF: country={} year={} value={}", country,
                ef.getEmissionFactorValue() != null ? ef.getEmissionFactorValue().getYear() : "?", efValueOf(ef));
        return ef;
    }

    private static BigDecimal efValueOf(EmissionFactor ef) {
        if (ef == null || ef.getEmissionFactorValue() == null) return null;
        return ef.getEmissionFactorValue().getValue();
    }

    /**
     * The post-026 expressions divide quantity × factor by 1000 because the factors in table
     * emission_factors are kgCO2e per unit (seeds post-006 and post-013). Any other nominator
     * would give a result in the wrong unit, so the computation is aborted.
     */
    static void requireKgCo2eNominator(EmissionFactor ef, String formulaCode) {
        String nominator = ef != null && ef.getNominator() != null ? ef.getNominator().getNominator() : null;
        if (!EF_NOMINATOR_KG_CO2E.equals(nominator)) {
            throw new EmissionFactorUnitException("Formula " + formulaCode + ": emission factor id="
                    + (ef != null ? ef.getId() : null) + " ('" + (ef != null ? ef.getEmissionFactorName() : null)
                    + "') has nominator '" + nominator + "', expected '" + EF_NOMINATOR_KG_CO2E
                    + "'. Result would not be in t CO2e; computation aborted.");
        }
    }

    private static void putUnit(Map<String, String> variableUnits, String var, String unit) {
        if (unit != null && !unit.isBlank()) variableUnits.put(var, unit);
    }

    // ---------------------------------------------------------------
    // HELPERS
    // ---------------------------------------------------------------
    private BigDecimal resolveEmissionFactorValue(CalculationAnswer answer) {
        if (answer.getEmissionFactor() == null) return null;
        EmissionFactor ef = answer.getEmissionFactor();
        if (ef.getEmissionFactorValue() == null) return null;
        return ef.getEmissionFactorValue().getValue();
    }

    private Set<String> getPassCodesForFormula(CalculationFormula formula, List<CalculationAnswer> allAnswers) {
        String stepCode = formula.getStepCode();
        Set<String> codes = allAnswers.stream()
                .filter(a -> stepCode != null && a.getQuestion() != null && stepCode.equals(a.getQuestion().getStepCode()))
                .map(CalculationAnswer::getPassCode)
                .collect(Collectors.toSet());

        if (codes.isEmpty() || (codes.size() == 1 && codes.contains(null))) {
            return Collections.singleton(null);
        }

        codes.remove(null);
        return codes;
    }

    /**
     * Returns ALL answers for a question with the given passCode, ordered by id (chronological).
     */
    private List<CalculationAnswer> findAllAnswers(
            List<CalculationAnswer> allAnswers, Long questionId, String passCode) {
        return allAnswers.stream()
                .filter(a -> a.getQuestion().getId().equals(questionId))
                .filter(a -> passCode == null ? a.getPassCode() == null : passCode.equals(a.getPassCode()))
                .collect(Collectors.toList());
    }

    /**
     * Returns the entry at {@code index} for the given question + passCode.
     * Returns null if index is out of range (entry doesn't exist for this question).
     */
    private CalculationAnswer findAnswerByIndex(
            List<CalculationAnswer> allAnswers, Long questionId, String passCode, int index) {
        List<CalculationAnswer> matches = findAllAnswers(allAnswers, questionId, passCode);
        if (index >= 0 && index < matches.size()) return matches.get(index);
        return null;
    }

    /**
     * Determines how many times the formula's step was visited by counting
     * answers for input questions that live on the formula's step.
     */
    private int determineEntryCount(CalculationFormula formula, List<CalculationFormulaInput> inputs,
            List<CalculationAnswer> allAnswers, String passCode) {
        String stepCode = formula.getStepCode();
        int maxCount = 1;
        for (CalculationFormulaInput input : inputs) {
            if (input.getQuestion() != null && stepCode != null
                    && stepCode.equals(input.getQuestion().getStepCode())) {
                int count = findAllAnswers(allAnswers, input.getQuestion().getId(), passCode).size();
                maxCount = Math.max(maxCount, count);
            }
        }
        return maxCount;
    }

    /**
     * Legacy single-answer lookup. Used for questions on steps OTHER than the formula's
     * step (where only one answer is expected).
     */
    private CalculationAnswer findAnswer(
            List<CalculationAnswer> allAnswers, Long calculationId, Long questionId, String passCode) {

        Optional<CalculationAnswer> match;

        if (passCode != null) {
            match = allAnswers.stream()
                    .filter(a -> a.getQuestion().getId().equals(questionId) && passCode.equals(a.getPassCode()))
                    .reduce((first, second) -> second);

            if (match.isPresent()) return match.get();
        }

        match = allAnswers.stream()
                .filter(a -> a.getQuestion().getId().equals(questionId) && a.getPassCode() == null)
                .reduce((first, second) -> second);

        return match.orElse(
                allAnswers.stream()
                        .filter(a -> a.getQuestion().getId().equals(questionId))
                        .reduce((first, second) -> second)
                        .orElse(null)
        );
    }

    private BigDecimal parseAnswerValue(CalculationAnswer answer) {
        String text = answer.getValueText();
        return parseBigDecimal(text);
    }

    private BigDecimal parseBigDecimal(String text) {
        if (text == null || text.isBlank()) return null;
        try {
            return new BigDecimal(text.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private CalculationResultItem buildItem(
            CalculationFormula formula,
            String passCode,
            Integer entryIndex,
            Map<String, BigDecimal> variables,
            Map<String, String> variableUnits,
            BigDecimal resultValue) {

        CalculationResultItem item = new CalculationResultItem();
        item.setFormula(formula);
        item.setFormulaCode(formula.getCode());
        item.setOutputCode(formula.getOutputCode());
        item.setPassCode(passCode);
        item.setEntryIndex(entryIndex);
        item.setExpression(formula.getExpression());
        item.setResultValue(resultValue);
        item.setUnit(T_CO2E_FORMULAS.contains(formula.getCode()) ? UNIT_T_CO2E : null);

        try {
            item.setInputSnapshot(objectMapper.writeValueAsString(buildDisplaySnapshot(variables, variableUnits)));
        } catch (Exception e) {
            item.setInputSnapshot("{}");
        }

        return item;
    }

    private Map<String, String> buildDisplaySnapshot(
            Map<String, BigDecimal> variables,
            Map<String, String> variableUnits) {
        Map<String, String> display = new LinkedHashMap<>();
        for (Map.Entry<String, BigDecimal> entry : variables.entrySet()) {
            String key = entry.getKey();
            BigDecimal value = entry.getValue();
            String unit = variableUnits != null ? variableUnits.get(key) : null;
            String raw = value == null ? "" : value.stripTrailingZeros().toPlainString();
            display.put(key, (unit != null && !unit.isBlank()) ? (raw + " " + unit) : raw);
        }
        return display;
    }

    private String resolveUnitFromAnswer(CalculationAnswer answer, String variableName) {
        if (answer == null) return null;

        EmissionFactor ef = answer.getEmissionFactor();
        if (ef != null) {
            if ("QTY".equals(variableName) && ef.getDenominator() != null) {
                return ef.getDenominator().getDenominator();
            }
            if ("EF_VALUE".equals(variableName)) {
                return buildEmissionFactorUnit(ef);
            }
        }

        if (answer.getQuestion() == null || answer.getQuestion().getCode() == null) return null;
        String questionCode = answer.getQuestion().getCode();

        if (questionCode.endsWith("_PCT") || questionCode.contains("PERCENT") || "ALU_CE_CURRENT_EFFICIENCY".equals(questionCode)) return "%";
        return QUESTION_INPUT_UNITS.get(questionCode);
    }

    private String buildEmissionFactorUnit(EmissionFactor ef) {
        if (ef == null) return null;
        String nominator = ef.getNominator() != null ? ef.getNominator().getNominator() : null;
        String denominator = ef.getDenominator() != null ? ef.getDenominator().getDenominator() : null;
        if (nominator != null && !nominator.isBlank() && denominator != null && !denominator.isBlank()) return nominator + "/" + denominator;
        if (nominator != null && !nominator.isBlank()) return nominator;
        if (denominator != null && !denominator.isBlank()) return denominator;
        return null;
    }

    /**
     * Returns the computed result for a calculation, if it exists.
     */
    @Transactional(readOnly = true)
    public Optional<CalculationResult> getByCalculationId(Long calculationId) {
        return resultRepository.findByCalculation_Id(calculationId);
    }
}
