package com.cbam.backend.cost_calculator.controller;

import com.cbam.backend.cost_calculator.service.CostCalculatorService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import web.dto.request.CostCalculatorRequest;
import web.dto.response.CostCalculatorDefaultsResponse;
import web.dto.response.CostCalculatorResponse;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/cost-calculator")
@Validated
public class CostCalculatorController {

    @Autowired
    private CostCalculatorService costCalculatorService;

    @GetMapping("/defaults")
    public ResponseEntity<Map<String, Object>> getDefaults() {
        try {
            CostCalculatorDefaultsResponse defaults = costCalculatorService.getDefaults();
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("defaults", defaults);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @PostMapping("/compare")
    public ResponseEntity<Map<String, Object>> compare(@Valid @RequestBody CostCalculatorRequest request) {
        try {
            CostCalculatorResponse result = costCalculatorService.calculate(request);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("result", result);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException | com.cbam.backend.common.exceptions.BadRequestException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
}
