package com.cbam.backend.question.controller;

import com.cbam.backend.question.service.StepRouteRuleService;
import com.cbam.backend.question.persistence.entity.StepRouteRule;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/step-route-rules")
@Validated
public class StepRouteRuleController {

    @Autowired
    private StepRouteRuleService stepRouteRuleService;

    @PostMapping("/create")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> create(@Valid @RequestBody StepRouteRule rule) {
        try {
            StepRouteRule saved = stepRouteRuleService.create(rule);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Step route rule created successfully");
            response.put("stepRouteRule", saved);

            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getAll(
            @PageableDefault(size = 50) Pageable pageable
    ) {
        try {
            Page<StepRouteRule> list = stepRouteRuleService.getAll(pageable);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("count", list.getNumberOfElements());
            response.put("stepRouteRules", list.getContent());
            response.put("total", list.getTotalElements());
            response.put("page", list.getNumber());
            response.put("size", list.getSize());

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getById(@PathVariable Long id) {
        try {
            StepRouteRule rule = stepRouteRuleService.getById(id);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("stepRouteRule", rule);

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }

    @GetMapping("/from-step")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getByFromStep(@RequestParam @NotBlank String fromStepCode) {
        try {
            List<StepRouteRule> list = stepRouteRuleService.getByFromStepCode(fromStepCode);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("count", list.size());
            response.put("stepRouteRules", list);

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> delete(@PathVariable Long id) {
        try {
            stepRouteRuleService.deleteById(id);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Step route rule deleted successfully");

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }
}
