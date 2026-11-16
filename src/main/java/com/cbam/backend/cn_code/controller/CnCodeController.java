package com.cbam.backend.cn_code.controller;

import com.cbam.backend.cn_code.persistence.entity.CnCode;
import com.cbam.backend.cn_code.service.CnCodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/cn-codes")
public class CnCodeController {

    @Autowired
    private CnCodeService cnCodeService;

    @GetMapping("/active")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> getActiveOrdered(
            @RequestParam(name = "sector", required = false) String sector) {
        try {
            // No sector -> ALUMINIUM (unchanged list for the existing aluminium wizard).
            List<CnCode> cnCodes = cnCodeService.getActiveOrdered(sector);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("count", cnCodes.size());
            response.put("cnCodes", cnCodes);

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
}
