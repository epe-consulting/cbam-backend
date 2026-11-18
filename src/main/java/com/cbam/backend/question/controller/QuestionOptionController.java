package com.cbam.backend.question.controller;

import com.cbam.backend.common.i18n.SupportedLanguages;
import com.cbam.backend.question.persistence.entity.QuestionOption;
import com.cbam.backend.question.service.QuestionOptionService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import web.dto.response.QuestionOptionDto;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@RestController
@RequestMapping("/question-options")
@Validated
public class QuestionOptionController {

    @Autowired
    private QuestionOptionService questionOptionService;

    @PostMapping("/create")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> create(@Valid @RequestBody QuestionOption option) {
        try {
            QuestionOption saved = questionOptionService.create(option);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Question option created successfully");
            response.put("questionOption", saved);

            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> getById(@PathVariable Long id, Locale locale) {
        try {
            QuestionOptionDto option = questionOptionService.getByIdLocalized(id, SupportedLanguages.of(locale));

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("questionOption", option);

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }

    @GetMapping("/by-question")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> getByQuestionId(@RequestParam @NotNull Long questionId, Locale locale) {
        try {
            List<QuestionOptionDto> list = questionOptionService.getByQuestionIdLocalized(questionId, SupportedLanguages.of(locale));

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("count", list.size());
            response.put("questionOptions", list);

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    @GetMapping("/by-question-code")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> getByQuestionIdAndCode(
            @RequestParam @NotNull Long questionId,
            @RequestParam @NotBlank String code,
            Locale locale
    ) {
        try {
            QuestionOptionDto option = questionOptionService.getByQuestionIdAndCodeLocalized(
                    questionId, code, SupportedLanguages.of(locale));

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("questionOption", option);

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }
}
