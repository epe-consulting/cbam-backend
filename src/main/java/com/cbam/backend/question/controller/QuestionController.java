package com.cbam.backend.question.controller;

import com.cbam.backend.question.persistence.entity.Question;
import com.cbam.backend.question.service.QuestionService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import web.dto.request.QuestionWithOptionsDto;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/questions")
@Validated
public class QuestionController {

    @Autowired
    private QuestionService questionService;

    @PostMapping("/create")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> create(@Valid @RequestBody Question question) {
        try {
            Question saved = questionService.create(question);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Question created successfully");
            response.put("question", saved);

            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    @GetMapping("/all")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> getAll(
            @PageableDefault(size = 50) Pageable pageable
    ) {
        try {
            Page<Question> list = questionService.getAll(pageable);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("count", list.getNumberOfElements());
            response.put("questions", list.getContent());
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
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> getById(@PathVariable Long id) {
        try {
            Question q = questionService.getById(id);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("question", q);

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }

    @GetMapping("/by-code")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> getByCode(@RequestParam @NotBlank String code) {
        try {
            Question q = questionService.getByCode(code);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("question", q);

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }

    @GetMapping("/by-step")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> getByStep(@RequestParam @NotBlank String stepCode) {
        try {
            List<Question> list = questionService.getByStepCode(stepCode);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("count", list.size());
            response.put("questions", list);

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    @GetMapping("/with-options")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> getByStepWithOptions(@RequestParam @NotBlank String stepCode) {
        List<QuestionWithOptionsDto> list = questionService.getQuestionsWithOptionsByStepCode(stepCode);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("count", list.size());
        response.put("questions", list);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/next-step")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> getNextStep(
            @RequestParam @NotNull Long calculationId,
            @RequestParam @NotBlank String fromStepCode
    ) {
        QuestionService.NextStepResult next = questionService.resolveNextStepWithQuestions(calculationId, fromStepCode);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("fromStepCode", next.fromStepCode);
        response.put("toStepCode", next.toStepCode);
        response.put("count", next.questions.size());
        response.put("questions", next.questions);

        return ResponseEntity.ok(response);
    }
}
