package com.cbam.backend.calculation_result.controller;

import com.cbam.backend.calculation_result.persistence.entity.CalculationResult;
import com.cbam.backend.calculation_result.service.CalculationResultService;
import com.cbam.backend.common.exceptions.NotFoundException;
import web.dto.response.CalculationResultResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/calculations")
@Validated
public class CalculationResultController {

    @Autowired
    private CalculationResultService calculationResultService;

    /**
     * Returns the computed emission result for a calculation, including all result items.
     */
    @GetMapping("/{id}/result")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> getResult(@PathVariable Long id) {
        try {
            CalculationResult result = calculationResultService.getByCalculationId(id)
                    .orElseThrow(() -> new NotFoundException(
                            "No computed result found for calculationId=" + id));

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("result", CalculationResultResponse.from(result));
            return ResponseEntity.ok(response);
        } catch (NotFoundException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    /**
     * Manually re-triggers emission computation for a calculation. Admin only.
     */
    @PostMapping("/{id}/result/recompute")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> recompute(@PathVariable Long id) {
        try {
            CalculationResult result = calculationResultService.computeAndStore(id);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Recomputation completed");
            response.put("result", CalculationResultResponse.from(result));
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }
}
