package com.cbam.backend.question.controller;

import com.cbam.backend.common.i18n.SupportedLanguages;
import com.cbam.backend.question.persistence.entity.Question;
import com.cbam.backend.question.service.QuestionService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import web.dto.request.QuestionWithOptionsDto;
import web.dto.response.QuestionDto;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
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
    public ResponseEntity<Map<String, Object>> getAll(Locale locale) {
        try {
            List<QuestionDto> list = questionService.getAllLocalized(SupportedLanguages.of(locale));

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("count", list.size());
            response.put("questions", list);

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
    public ResponseEntity<Map<String, Object>> getById(@PathVariable Long id, Locale locale) {
        try {
            QuestionDto q = questionService.getByIdLocalized(id, SupportedLanguages.of(locale));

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
    public ResponseEntity<Map<String, Object>> getByCode(@RequestParam @NotBlank String code, Locale locale) {
        try {
            QuestionDto q = questionService.getByCodeLocalized(code, SupportedLanguages.of(locale));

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
    public ResponseEntity<Map<String, Object>> getByStep(@RequestParam @NotBlank String stepCode, Locale locale) {
        try {
            List<QuestionDto> list = questionService.getByStepCodeLocalized(stepCode, SupportedLanguages.of(locale));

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
    public ResponseEntity<Map<String, Object>> getByStepWithOptions(@RequestParam @NotBlank String stepCode, Locale locale) {
        List<QuestionWithOptionsDto> list = questionService.getQuestionsWithOptionsByStepCode(stepCode, SupportedLanguages.of(locale));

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
            @RequestParam @NotBlank String fromStepCode,
            Locale locale
    ) {
        QuestionService.NextStepResult next = questionService.resolveNextStepWithQuestions(
                calculationId, fromStepCode, SupportedLanguages.of(locale));

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("fromStepCode", next.fromStepCode);
        response.put("toStepCode", next.toStepCode);
        response.put("count", next.questions.size());
        response.put("questions", next.questions);

        return ResponseEntity.ok(response);
    }
}
