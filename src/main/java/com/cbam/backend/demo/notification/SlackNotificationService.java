package com.cbam.backend.demo.notification;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class SlackNotificationService {

    private static final Logger log = LoggerFactory.getLogger(SlackNotificationService.class);

    @Value("${slack.demo-webhook-url:}")
    private String demoWebhookUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    @PostConstruct
    public void logSlackConfig() {
        if (demoWebhookUrl == null || demoWebhookUrl.isBlank()) {
            log.info("Slack demo webhook: not configured (demo requests will succeed but no Slack message). Set slack.demo-webhook-url or run with profile 'local'.");
        } else {
            log.info("Slack demo webhook: configured");
        }
    }

    /**
     * Sends a demo request notification to Slack. If the webhook URL is not configured,
     * logs a warning and returns without sending.
     */
    public void sendDemoRequestNotification(String name, String email, String company, String message) {
        if (demoWebhookUrl == null || demoWebhookUrl.isBlank()) {
            log.warn("Slack demo webhook URL not configured; skipping notification for demo request from {}", email);
            return;
        }
        try {
            StringBuilder text = new StringBuilder();
            text.append("*New demo request!*\n\n");
            text.append("• *Name:* ").append(escapeSlack(name)).append("\n");
            text.append("• *Email:* ").append(escapeSlack(email)).append("\n");
            if (company != null && !company.isBlank()) {
                text.append("• *Company:* ").append(escapeSlack(company)).append("\n");
            }
            if (message != null && !message.isBlank()) {
                text.append("• *Message:* ").append(escapeSlack(message)).append("\n");
            }
            Map<String, Object> body = new HashMap<>();
            body.put("text", text.toString());
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
            restTemplate.postForObject(demoWebhookUrl, request, String.class);
            log.info("Slack notification sent for demo request from {}", email);
        } catch (Exception e) {
            log.error("Failed to send Slack notification for demo request from {}: {}", email, e.getMessage());
            throw new RuntimeException("Failed to send notification", e);
        }
    }

    private static String escapeSlack(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
