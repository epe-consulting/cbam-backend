package com.cbam.backend.demo.controller;

import com.cbam.backend.demo.notification.SlackNotificationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import web.dto.request.DemoRequest;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/demo-request")
public class DemoController {

    @Autowired
    private SlackNotificationService slackNotificationService;

    @PostMapping
    public ResponseEntity<Map<String, Object>> submitDemoRequest(@Valid @RequestBody DemoRequest request) {
        Map<String, Object> response = new HashMap<>();
        try {
            slackNotificationService.sendDemoRequestNotification(
                    request.getName(),
                    request.getEmail(),
                    request.getCompany(),
                    request.getMessage()
            );
            response.put("success", true);
            response.put("message", "Thank you! We'll be in touch soon.");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            response.put("success", false);
            response.put("message", e.getMessage() != null ? e.getMessage() : "Something went wrong. Please try again.");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}
