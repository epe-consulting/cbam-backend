package com.cbam.backend.report.controller;

import com.cbam.backend.report.service.ReportStorageService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/reports")
public class ReportController {

    private final ReportStorageService reportStorageService;

    public ReportController(ReportStorageService reportStorageService) {
        this.reportStorageService = reportStorageService;
    }

    public record UploadRequest(
            @NotNull Long companyId,
            @NotBlank String fileName,
            @NotBlank String htmlContent
    ) {}

    @PostMapping("/upload")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> upload(@Valid @RequestBody UploadRequest body) {
        Map<String, Object> response = new HashMap<>();
        try {
            ReportStorageService.StoredReport stored = reportStorageService.upload(
                    body.companyId(), body.fileName(), body.htmlContent());
            response.put("success", true);
            response.put("message", "Report uploaded successfully");
            response.put("report", toMap(stored));
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (RuntimeException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            HttpStatus status = e.getClass().getSimpleName().contains("AccessDenied")
                    ? HttpStatus.FORBIDDEN
                    : HttpStatus.BAD_REQUEST;
            return ResponseEntity.status(status).body(response);
        }
    }

    @GetMapping("/company/{companyId}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> list(@PathVariable Long companyId) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<ReportStorageService.StoredReport> reports = reportStorageService.listByCompany(companyId);
            response.put("success", true);
            response.put("count", reports.size());
            response.put("reports", reports.stream().map(this::toMap).toList());
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            response.put("reports", List.of());
            HttpStatus status = e.getClass().getSimpleName().contains("AccessDenied")
                    ? HttpStatus.FORBIDDEN
                    : HttpStatus.BAD_REQUEST;
            return ResponseEntity.status(status).body(response);
        }
    }

    @GetMapping("/company/{companyId}/file/{fileName}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Resource> download(
            @PathVariable Long companyId,
            @PathVariable String fileName
    ) {
        Resource resource = reportStorageService.loadAsResource(companyId, fileName);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + fileName + "\"")
                .contentType(MediaType.TEXT_HTML)
                .body(resource);
    }

    private Map<String, Object> toMap(ReportStorageService.StoredReport report) {
        Map<String, Object> map = new HashMap<>();
        map.put("name", report.name());
        map.put("fileName", report.fileName());
        map.put("contentLength", report.contentLength());
        map.put("lastModified", report.lastModified());
        map.put("url", "/reports/company/" + report.name().split("/")[0] + "/file/" + report.fileName());
        return map;
    }
}
