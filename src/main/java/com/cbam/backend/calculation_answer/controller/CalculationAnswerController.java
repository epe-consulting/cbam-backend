package com.cbam.backend.calculation_answer.controller;

import com.cbam.backend.calculation_answer.persistence.entity.CalculationAnswer;
import com.cbam.backend.calculation_answer.service.CalculationAnswerService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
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
}
