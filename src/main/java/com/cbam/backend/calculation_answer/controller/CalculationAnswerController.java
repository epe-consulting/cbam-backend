package com.cbam.backend.calculation_answer.controller;

import com.cbam.backend.calculation_answer.persistence.entity.CalculationAnswer;
import com.cbam.backend.calculation_answer.service.CalculationAnswerService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import web.dto.response.ProductInfoSummaryResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/calculation-answers")
@Validated
public class CalculationAnswerController {

    @Autowired
    private CalculationAnswerService calculationAnswerService;

    /**
     * Upserts by (calculation_id, question_id) pair.
     */
    @PostMapping("/upsert")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> upsert(@Valid @RequestBody CalculationAnswer answer) {
        try {
            CalculationAnswer saved = calculationAnswerService.upsert(answer);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Calculation answer saved successfully");
            response.put("calculationAnswer", saved);

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> getById(@PathVariable Long id) {
        try {
            CalculationAnswer a = calculationAnswerService.getById(id);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("calculationAnswer", a);

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }

    @GetMapping("/by-calculation")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> getByCalculationId(@RequestParam @NotNull Long calculationId) {
        try {
            List<CalculationAnswer> list = calculationAnswerService.getByCalculationId(calculationId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("count", list.size());
            response.put("calculationAnswers", list);

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    @GetMapping("/by-question")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getByQuestionId(@RequestParam @NotNull Long questionId) {
        try {
            List<CalculationAnswer> list = calculationAnswerService.getByQuestionId(questionId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("count", list.size());
            response.put("calculationAnswers", list);

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    @GetMapping("/by-calculation-question")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> getByCalculationIdAndQuestionId(
            @RequestParam @NotNull Long calculationId,
            @RequestParam @NotNull Long questionId
    ) {
        try {
            CalculationAnswer a = calculationAnswerService.getByCalculationIdAndQuestionId(calculationId, questionId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("calculationAnswer", a);

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }

    /**
     * Returns all answers for the given calculation and question (e.g. multiple precursor entries).
     * Use for steps that allow multiple rows: ALU_PRECURSOR_ENTRY (vrsta, kolicina, ugradjene_emisije).
     */
    @GetMapping("/by-calculation-and-question-list")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> getByCalculationIdAndQuestionIdList(
            @RequestParam @NotNull Long calculationId,
            @RequestParam @NotNull Long questionId
    ) {
        try {
            List<CalculationAnswer> list = calculationAnswerService.getByCalculationIdAndQuestionIdList(calculationId, questionId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("count", list.size());
            response.put("calculationAnswers", list);

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    /**
     * Returns calculation answers with human-readable labels for question, option, and emission factor.
     * Used by the "Edit" view on the calculations list.
     */
    @GetMapping("/detail/by-calculation")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> getDetailByCalculationId(@RequestParam @NotNull Long calculationId,
                                                                        java.util.Locale locale) {
        try {
            List<Map<String, Object>> details = calculationAnswerService.getDetailsByCalculationId(
                    calculationId, com.cbam.backend.common.i18n.SupportedLanguages.of(locale));
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("count", details.size());
            response.put("answers", details);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    /**
     * Returns compact PRODUCT_INFO values from calculation_answer:
     * CBAM_PRODUCT_CATEGORY, CBAM_REPORTING_PERIOD_FROM, CBAM_REPORTING_PERIOD_TO.
     */
    @GetMapping("/product-info/by-calculation")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> getProductInfoByCalculationId(@RequestParam @NotNull Long calculationId) {
        try {
            ProductInfoSummaryResponse summary = calculationAnswerService.getProductInfoSummaryByCalculationId(calculationId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("productInfo", summary);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    /**
     * Deletes all calculation_answer rows for the given calculation and question IDs (e.g. when user presses Back from a step).
     * Request body: { "calculationId": number, "questionIds": number[] [, "latestVisitAnchorQuestionId": number ] }
     * With latestVisitAnchorQuestionId only the latest visit's rows are deleted (see CalculationAnswerService#deleteLatestVisit).
     */
    @DeleteMapping("/by-calculation-and-questions")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> deleteByCalculationIdAndQuestionIds(@RequestBody Map<String, Object> body) {
        try {
            Long calculationId = body.get("calculationId") != null ? ((Number) body.get("calculationId")).longValue() : null;
            @SuppressWarnings("unchecked")
            List<Number> qIds = (List<Number>) body.get("questionIds");
            List<Long> questionIds = qIds != null ? qIds.stream().map(Number::longValue).toList() : List.of();
            if (calculationId == null || questionIds.isEmpty()) {
                Map<String, Object> error = new HashMap<>();
                error.put("success", false);
                error.put("message", "calculationId and questionIds are required");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }
            // Optional: only the latest visit of a step visited several times (aluminium flue gas).
            Long anchorQuestionId = body.get("latestVisitAnchorQuestionId") != null
                    ? ((Number) body.get("latestVisitAnchorQuestionId")).longValue() : null;
            int deleted = anchorQuestionId != null
                    ? calculationAnswerService.deleteLatestVisit(calculationId, questionIds, anchorQuestionId)
                    : calculationAnswerService.deleteByCalculationIdAndQuestionIds(calculationId, questionIds);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("deleted", deleted);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }
}
