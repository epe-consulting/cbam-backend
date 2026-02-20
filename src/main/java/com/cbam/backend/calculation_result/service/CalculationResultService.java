package com.cbam.backend.calculation_result.service;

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
import com.cbam.backend.common.service.AbstractLoggingService;
import com.cbam.backend.emissions.persistence.entity.EmissionFactor;
import com.cbam.backend.emissions.repository.EmissionFactorRepository;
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

    private static final int DEFAULT_REPORT_YEAR = 2025;

    private static final Map<String, String> FUEL_OPTION_TO_EF_NAME = Map.of(
            "COAL", "Coal (electricity generation)",
            "NATURAL_GAS", "Natural gas",
            "FUEL_OIL", "Burning oil",
            "MAZUT", "Fuel oil",
            "BIOMASS", "Wood logs",
            "BIOGAS", "Biogas"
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
        int reportYear = DEFAULT_REPORT_YEAR;

        resultRepository.findByCalculation_Id(calculationId).ifPresent(existing -> {
            log.info("Deleting existing result id={} for calculationId={}", existing.getId(), calculationId);
            resultRepository.delete(existing);
            resultRepository.flush();
        });

        List<CalculationFormula> formulas = formulaRepository.findByIsActiveTrue();
        List<CalculationAnswer> allAnswers = answerRepository.findByCalculation_IdOrderByIdAsc(calculationId);

        log.info("Loaded {} active formulas and {} answers for calculationId={}", formulas.size(), allAnswers.size(), calculationId);

        CalculationResult result = new CalculationResult();
        result.setCalculation(calculation);
        result.setReportYear(reportYear);
        result.setStatus("COMPUTED");

        List<CalculationResultItem> allItems = new ArrayList<>();

        for (CalculationFormula formula : formulas) {
            try {
                List<CalculationResultItem> items = processFormula(formula, calculation, allAnswers, reportYear, country);
                if (!items.isEmpty()) {
                    log.info("Formula {} produced {} result(s)", formula.getCode(), items.size());
                }
                allItems.addAll(items);
            } catch (Exception e) {
                log.warn("Error processing formula code={}: {}", formula.getCode(), e.getMessage(), e);
            }
        }

        Map<String, Long> stepMinAnswerId = new HashMap<>();
        for (CalculationAnswer a : allAnswers) {
            String sc = a.getQuestion() != null ? a.getQuestion().getStepCode() : null;
            if (sc != null) {
                stepMinAnswerId.merge(sc, a.getId(), Math::min);
            }
        }
        allItems.sort(Comparator.comparingLong(item -> {
            CalculationFormula f = item.getFormula();
            return f != null && f.getStepCode() != null
                    ? stepMinAnswerId.getOrDefault(f.getStepCode(), Long.MAX_VALUE)
                    : Long.MAX_VALUE;
        }));

        BigDecimal total = allItems.stream()
                .map(CalculationResultItem::getResultValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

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
            Map<String, BigDecimal> variables = new LinkedHashMap<>();
            boolean allResolved = true;

            for (CalculationFormulaInput input : inputs) {
                BigDecimal value = resolveStandardVariable(
                        input, formula, calculation, allAnswers, passCode, reportYear, country);
                if (value == null) {
                    log.debug("Formula {} variable {} could not be resolved (passCode={}, questionId={})",
                            formula.getCode(), input.getVariableName(), passCode,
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

            // Resolve dynamic variables not in formula_input (e.g., EF_VALUE for country-based formulas)
            if (isCountryBasedFormula(formula.getCode()) && !variables.containsKey("EF_VALUE")) {
                BigDecimal efValue = resolveCountryBasedEF(country, reportYear);
                if (efValue == null) {
                    log.debug("Formula {} skipped: country-based EF_VALUE could not be resolved (country={}, year={})",
                            formula.getCode(), country, reportYear);
                    continue;
                }
                variables.put("EF_VALUE", efValue);
            }

            BigDecimal result = ExpressionEvaluator.evaluate(formula.getExpression(), variables);
            if (result == null) {
                log.debug("Formula {} expression evaluation returned null: expr={} vars={}", formula.getCode(), formula.getExpression(), variables);
                continue;
            }

            CalculationResultItem item = buildItem(formula, passCode, null, variables, result);
            items.add(item);
        }

        return items;
    }

    private BigDecimal resolveStandardVariable(
            CalculationFormulaInput input,
            CalculationFormula formula,
            Calculation calculation,
            List<CalculationAnswer> allAnswers,
            String passCode,
            int reportYear,
            String country) {

        String varName = input.getVariableName();
        Long questionId = input.getQuestion().getId();

        // -- Anode effect frequency lookups --
        if ("ALU_PFC_ANODE_EFFECT_FREQUENCY".equals(formula.getCode())
                && ("SEF_CF4".equals(varName) || "FC2F6".equals(varName))) {
            return resolveAnodeEffectFrequency(varName, questionId, calculation.getId(), allAnswers, passCode);
        }

        // -- Anode effect overvoltage lookups --
        if ("ALU_PFC_ANODE_EFFECT_OVERVOLTAGE".equals(formula.getCode())
                && ("SEF_CF4".equals(varName) || "FC2F6".equals(varName))) {
            return resolveAnodeEffectOvervoltage(varName, questionId, calculation.getId(), allAnswers, passCode);
        }

        // -- Country-based EF (handled at processStandardFormula level after inputs loop) --
        if ("EF_VALUE".equals(varName) && isCountryBasedFormula(formula.getCode())) {
            return resolveCountryBasedEF(country, reportYear);
        }

        // -- Default: read answer value as BigDecimal --
        CalculationAnswer answer = findAnswer(allAnswers, calculation.getId(), questionId, passCode);
        if (answer == null) {
            log.debug("No answer found for questionId={} passCode={} (formula={} var={})", questionId, passCode, formula.getCode(), varName);
            return null;
        }
        return parseAnswerValue(answer);
    }

    private boolean isCountryBasedFormula(String code) {
        return "ALU_GRID_ELECTRICITY_EMISSIONS".equals(code)
                || "ALU_PPA_ELECTRICITY_EMISSIONS_NO_EF".equals(code);
    }

    /**
     * For formulas that come in conditional pairs (e.g. with-carbon vs default),
     * check whether the user's selection actually matches this formula variant.
     * Returns true if the formula is NOT conditional, or if the selection matches.
     */
    private boolean shouldRunConditionalFormula(String formulaCode, List<CalculationAnswer> allAnswers) {
        switch (formulaCode) {
            // Flue gas: SODA_ASH vs LIMESTONE vs NOTHING
            case "ALU_FLUE_GAS_SODA_ASH":
                return "SODA_ASH".equals(getAnswerOptionCode(allAnswers, "ALU_FLUE_GAS_TREATMENT"));
            case "ALU_FLUE_GAS_LIMESTONE":
                return "LIMESTONE".equals(getAnswerOptionCode(allAnswers, "ALU_FLUE_GAS_TREATMENT"));

            // Pre-baked anodes: with carbon % (YES) vs default (NO)
            case "ALU_ANODE_PREBAKED_WITH_CARBON":
                return "YES".equals(getAnswerOptionCode(allAnswers, "ALU_HAS_CARBON_PERCENT"));
            case "ALU_ANODE_PREBAKED_DEFAULT":
                return "NO".equals(getAnswerOptionCode(allAnswers, "ALU_HAS_CARBON_PERCENT"));

            // Söderberg anodes: with carbon % (YES) vs default (NO)
            case "ALU_ANODE_SODERBERG_WITH_CARBON":
                return "YES".equals(getAnswerOptionCode(allAnswers, "ALU_SODERBERG_HAS_CARBON_PERCENT"));
            case "ALU_ANODE_SODERBERG_DEFAULT":
                return "NO".equals(getAnswerOptionCode(allAnswers, "ALU_SODERBERG_HAS_CARBON_PERCENT"));

            // Secondary aluminium embedded: with value (YES) vs default (NO)
            case "ALU_SECONDARY_EMBEDDED_WITH_VALUE":
                return "YES".equals(getAnswerOptionCode(allAnswers, "ALU_SECONDARY_EMBEDDED_EMISSIONS"));
            case "ALU_SECONDARY_EMBEDDED_DEFAULT":
                return "NO".equals(getAnswerOptionCode(allAnswers, "ALU_SECONDARY_EMBEDDED_EMISSIONS"));

            // External suppliers embedded: with value (YES) vs default (NO)
            case "ALU_EXTERNAL_EMBEDDED_WITH_VALUE":
                return "YES".equals(getAnswerOptionCode(allAnswers, "ALU_EXTERNAL_EMBEDDED_DATA"));
            case "ALU_EXTERNAL_EMBEDDED_DEFAULT":
                return "NO".equals(getAnswerOptionCode(allAnswers, "ALU_EXTERNAL_EMBEDDED_DATA"));

            default:
                return true; // not a conditional formula — always run
        }
    }

    /** Look up the option code selected by the user for a given question code. */
    private String getAnswerOptionCode(List<CalculationAnswer> allAnswers, String questionCode) {
        return allAnswers.stream()
                .filter(a -> a.getQuestion() != null && questionCode.equals(a.getQuestion().getCode()))
                .findFirst()
                .map(CalculationAnswer::getValueText)
                .orElse(null);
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

            Map<String, BigDecimal> variables = new LinkedHashMap<>();
            variables.put("QTY", qty);
            variables.put("EF_VALUE", efValue);

            BigDecimal result = ExpressionEvaluator.evaluate(formula.getExpression(), variables);
            if (result == null) continue;

            CalculationResultItem item = buildItem(formula, answer.getPassCode(), entryIndex, variables, result);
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
            CalculationAnswer qtyAnswer = findAnswer(allAnswers, calculation.getId(), qtyInput.getQuestion().getId(), passCode);
            CalculationAnswer fuelTypeAnswer = findAnswer(allAnswers, calculation.getId(), efInput.getQuestion().getId(), passCode);

            if (qtyAnswer == null || fuelTypeAnswer == null) continue;

            BigDecimal qty = parseAnswerValue(qtyAnswer);
            if (qty == null) continue;

            String optionCode = fuelTypeAnswer.getValueText();
            if (optionCode == null) continue;

            if ("RENEWABLES".equals(optionCode)) {
                Map<String, BigDecimal> variables = Map.of("QTY", qty, "EF_VALUE", BigDecimal.ZERO);
                CalculationResultItem item = buildItem(formula, passCode, null, variables, BigDecimal.ZERO);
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

            Map<String, BigDecimal> variables = new LinkedHashMap<>();
            variables.put("QTY", qty);
            variables.put("EF_VALUE", efValue);

            BigDecimal result = ExpressionEvaluator.evaluate(formula.getExpression(), variables);
            if (result == null) continue;

            CalculationResultItem item = buildItem(formula, passCode, null, variables, result);
            items.add(item);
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

        String stepCode = formula.getStepCode();
        if (stepCode == null) return Collections.emptyList();

        List<CalculationAnswer> stepAnswers = allAnswers.stream()
                .filter(a -> a.getQuestion() != null && stepCode.equals(a.getQuestion().getStepCode()))
                .toList();

        if (stepAnswers.isEmpty()) return Collections.emptyList();

        List<CalculationResultItem> items = new ArrayList<>();
        int entryIndex = 0;

        for (CalculationAnswer answer : stepAnswers) {
            String json = answer.getValueText();
            if (json == null || json.isBlank()) continue;

            try {
                JsonNode node = objectMapper.readTree(json);
                BigDecimal qty = parseBigDecimal(node.has("kolicina") ? node.get("kolicina").asText() : null);
                BigDecimal embeddedEf = parseBigDecimal(node.has("ugradjene_emisije") ? node.get("ugradjene_emisije").asText() : null);

                if (qty == null || embeddedEf == null) continue;

                Map<String, BigDecimal> variables = new LinkedHashMap<>();
                variables.put("QTY", qty);
                variables.put("EMBEDDED_EF", embeddedEf);

                BigDecimal result = ExpressionEvaluator.evaluate(formula.getExpression(), variables);
                if (result == null) continue;

                CalculationResultItem item = buildItem(formula, answer.getPassCode(), entryIndex, variables, result);
                items.add(item);
                entryIndex++;
            } catch (Exception e) {
                log.warn("Failed to parse precursor JSON for answerId={}: {}", answer.getId(), e.getMessage());
            }
        }

        return items;
    }

    // ---------------------------------------------------------------
    // ANODE EFFECT LOOKUPS
    // ---------------------------------------------------------------
    private BigDecimal resolveAnodeEffectFrequency(
            String varName, Long questionId, Long calculationId,
            List<CalculationAnswer> allAnswers, String passCode) {

        CalculationAnswer techAnswer = findAnswer(allAnswers, calculationId, questionId, passCode);
        if (techAnswer == null) {
            log.debug("Anode effect frequency: no answer for questionId={} passCode={}", questionId, passCode);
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
            List<CalculationAnswer> allAnswers, String passCode) {

        CalculationAnswer techAnswer = findAnswer(allAnswers, calculationId, questionId, passCode);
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
    private BigDecimal resolveCountryBasedEF(String country, int reportYear) {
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
        BigDecimal val = ef.getEmissionFactorValue() != null ? ef.getEmissionFactorValue().getValue() : null;
        log.debug("Country-based EF: country={} year={} value={}", country,
                ef.getEmissionFactorValue() != null ? ef.getEmissionFactorValue().getYear() : "?", val);
        return val;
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
            BigDecimal resultValue) {

        CalculationResultItem item = new CalculationResultItem();
        item.setFormula(formula);
        item.setFormulaCode(formula.getCode());
        item.setOutputCode(formula.getOutputCode());
        item.setPassCode(passCode);
        item.setEntryIndex(entryIndex);
        item.setExpression(formula.getExpression());
        item.setResultValue(resultValue);

        try {
            item.setInputSnapshot(objectMapper.writeValueAsString(variables));
        } catch (Exception e) {
            item.setInputSnapshot("{}");
        }

        return item;
    }

    /**
     * Returns the computed result for a calculation, if it exists.
     */
    @Transactional(readOnly = true)
    public Optional<CalculationResult> getByCalculationId(Long calculationId) {
        return resultRepository.findByCalculation_Id(calculationId);
    }
}
