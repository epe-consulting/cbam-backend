package com.cbam.backend.cn_code.controller;

import com.cbam.backend.cn_code.persistence.entity.CnCode;
import com.cbam.backend.cn_code.service.CnCodeService;
import com.cbam.backend.common.i18n.NameTranslationService;
import com.cbam.backend.common.i18n.SupportedLanguages;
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
import java.util.Locale;
import java.util.Map;

@RestController
@RequestMapping("/cn-codes")
public class CnCodeController {

    @Autowired
    private CnCodeService cnCodeService;

    @Autowired
    private NameTranslationService nameTranslationService;

    /**
     * Active CN codes of a sector. {@code description} is returned in the request language
     * (Accept-Language / ?lang, cn_code_translation, pre/039); without a translation the original
     * English description is returned. Same JSON shape as the entity.
     */
    @GetMapping("/active")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> getActiveOrdered(
            @RequestParam(name = "sector", required = false) String sector, Locale locale) {
        try {
            // No sector -> ALUMINIUM (unchanged list for the existing aluminium wizard).
            List<CnCode> cnCodes = localize(cnCodeService.getActiveOrdered(sector), SupportedLanguages.of(locale));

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

    /** Detached copies with the localized description (entities themselves are not modified). */
    private List<CnCode> localize(List<CnCode> cnCodes, String lang) {
        Map<Long, String> descriptions =
                nameTranslationService.cnCodeDescriptions(NameTranslationService.ids(cnCodes, CnCode::getId), lang);
        return cnCodes.stream().map(c -> new CnCode(c.getId(), c.getCnCode(),
                NameTranslationService.pick(descriptions, c.getId(), c.getDescription()),
                c.getSortOrder(), c.getSector(), c.getAggregatedGoodsCategory(), c.getIsActive(), c.getCreatedAt()))
                .toList();
    }
}
