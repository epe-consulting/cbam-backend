package com.cbam.backend.monitoringplan;

/**
 * Rule version stored with every plan and every confirmed snapshot (user brief, section 6: a
 * confirmed version stores the rule version). Change it whenever a branching rule, field or
 * source mapping changes.
 *
 * <p>Sources of this rule set (docs/cbam-sources):
 * <ul>
 *   <li>Implementing Regulation (EU) 2025/2547 (OJ-L-202502547.pdf): Art. 4, Art. 5(5)-(6),
 *       Annex I points 2-3, Annex II A.5, B, C, D, E, F.</li>
 *   <li>Regulation (EU) 2023/956, consolidated 2025-10-20
 *       (CELEX-02023R0956-20251020-CBAM-Regulation-consolidated.pdf): Annex II.</li>
 *   <li>Guidance 05b Hydrogen (Guidance-05b-Sector-hydrogen.pdf) 2.3.3.3-2.3.3.4 (electrolysis).</li>
 * </ul>
 */
public final class MonitoringPlanRules {

  public static final String RULE_VERSION = "MP-2026-11-23.1";

  /** Plan status values. INTERNALLY_CONFIRMED is never independent verification. */
  public static final String STATUS_DRAFT = "DRAFT";
  public static final String STATUS_INTERNALLY_CONFIRMED = "INTERNALLY_CONFIRMED";

  /** Shown with every plan: internal confirmation and verification are separate. */
  public static final String VERIFICATION_NOTE =
      "Internal confirmation by the operator only; not an independent verification.";

  private MonitoringPlanRules() {
  }
}
