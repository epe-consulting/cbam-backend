package com.cbam.backend.monitoringplan.controller;

import com.cbam.backend.monitoringplan.service.MonitoringPlanService;
import com.cbam.backend.monitoringplan.service.MonitoringPlanService.Actor;
import com.cbam.backend.monitoringplan.service.MonitoringPlanService.NotConfirmableException;
import com.cbam.backend.monitoringplan.service.MpPlanLogic.Patch;
import com.cbam.backend.users.persistence.entity.User;
import com.cbam.backend.users.service.UserService;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Monitoring plan API ("Plan praćenja"). Users see only their own company's plans; admins all.
 * Response envelope as the other controllers: {success, ...}.
 */
@RestController
@RequestMapping("/monitoring-plans")
public class MonitoringPlanController {

  private final MonitoringPlanService service;
  private final UserService userService;

  public MonitoringPlanController(MonitoringPlanService service, UserService userService) {
    this.service = service;
    this.userService = userService;
  }

  /** "Kreiraj plan": create a prefilled draft or resume the existing plan of the installation. */
  @PostMapping("/installation/{installationId}")
  @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
  public ResponseEntity<Map<String, Object>> create(@PathVariable Long installationId) {
    return run("plan", () -> service.createOrResume(actor(), installationId));
  }

  @GetMapping("/installation/{installationId}")
  @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
  public ResponseEntity<Map<String, Object>> list(@PathVariable Long installationId) {
    return run("plans", () -> service.listForInstallation(actor(), installationId));
  }

  @GetMapping("/{planId}")
  @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
  public ResponseEntity<Map<String, Object>> get(@PathVariable Long planId) {
    return run("plan", () -> service.get(actor(), planId));
  }

  /** Autosave: body {"changes":[{"key":"...","value":<json>,"confirmed":true}]}. */
  @PatchMapping("/{planId}/fields")
  @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
  public ResponseEntity<Map<String, Object>> autosave(@PathVariable Long planId,
      @RequestBody JsonNode body) {
    List<Patch> patches = new ArrayList<>();
    for (JsonNode c : body.path("changes")) {
      JsonNode v = c.has("value") ? c.get("value") : null;
      Boolean conf = c.has("confirmed") && !c.get("confirmed").isNull()
          ? c.get("confirmed").asBoolean() : null;
      patches.add(new Patch(c.path("key").asText(), v, conf));
    }
    return run("plan", () -> service.autosave(actor(), planId, patches));
  }

  /** Body {"keys":["..."],"confirmed":true}. */
  @PostMapping("/{planId}/links/confirm")
  @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
  public ResponseEntity<Map<String, Object>> confirmLinks(@PathVariable Long planId,
      @RequestBody JsonNode body) {
    List<String> keys = new ArrayList<>();
    body.path("keys").forEach(k -> keys.add(k.asText()));
    boolean confirmed = body.path("confirmed").asBoolean(true);
    return run("plan", () -> service.confirmLinks(actor(), planId, keys, confirmed));
  }

  /** Documented link to a calculation of the same company. Body {"calculationId":1,"note":"..."}. */
  @PostMapping("/{planId}/calculation-links")
  @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
  public ResponseEntity<Map<String, Object>> linkCalculation(@PathVariable Long planId,
      @RequestBody JsonNode body) {
    return run("plan", () -> service.linkCalculation(actor(), planId,
        body.path("calculationId").asLong(), body.path("note").asText(null)));
  }

  @PostMapping("/{planId}/refresh")
  @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
  public ResponseEntity<Map<String, Object>> refresh(@PathVariable Long planId) {
    return run("plan", () -> service.refresh(actor(), planId));
  }

  /** Internal confirmation ("Interno potvrđen"); 409 with the open items if not possible. */
  @PostMapping("/{planId}/confirm")
  @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
  public ResponseEntity<Map<String, Object>> confirm(@PathVariable Long planId) {
    try {
      return run("plan", () -> service.confirm(actor(), planId));
    } catch (NotConfirmableException e) {
      Map<String, Object> r = new HashMap<>();
      r.put("success", false);
      r.put("message", e.getMessage());
      r.put("blockers", e.blockers());
      return ResponseEntity.status(HttpStatus.CONFLICT).body(r);
    }
  }

  @GetMapping("/{planId}/versions")
  @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
  public ResponseEntity<Map<String, Object>> versions(@PathVariable Long planId) {
    return run("versions", () -> service.versions(actor(), planId));
  }

  @GetMapping("/{planId}/versions/{versionNo}")
  @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
  public ResponseEntity<Map<String, Object>> version(@PathVariable Long planId,
      @PathVariable int versionNo) {
    return run("version", () -> service.version(actor(), planId, versionNo));
  }

  /** Previous / new comparison; to=0 compares with the current draft. */
  @GetMapping("/{planId}/compare")
  @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
  public ResponseEntity<Map<String, Object>> compare(@PathVariable Long planId,
      @RequestParam int from, @RequestParam(defaultValue = "0") int to) {
    return run("changes", () -> service.compare(actor(), planId, from, to));
  }

  private Actor actor() {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    boolean admin = auth.getAuthorities().stream()
        .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    User user = userService.getUserByUsername(auth.getName());
    return new Actor(user == null ? null : user.getId(), user == null ? null : user.getCompanyId(),
        admin);
  }

  private ResponseEntity<Map<String, Object>> run(String key, Supplier<Object> body) {
    Map<String, Object> r = new HashMap<>();
    try {
      r.put(key, body.get());
      r.put("success", true);
      return ResponseEntity.ok(r);
    } catch (AccessDeniedException e) {
      r.put("success", false);
      r.put("message", e.getMessage());
      return ResponseEntity.status(HttpStatus.FORBIDDEN).body(r);
    } catch (NotConfirmableException e) {
      throw e;
    } catch (IllegalArgumentException e) {
      r.put("success", false);
      r.put("message", e.getMessage());
      return ResponseEntity.badRequest().body(r);
    }
  }
}
