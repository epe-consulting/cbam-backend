package com.cbam.backend.aluminium2.model;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Optional;

/**
 * Cell technologies with the technology-specific PFC factors (minimum requirement) of
 * Implementing Regulation (EU) 2025/2547 Annex II B.7:
 * <ul>
 * <li>Method A (slope), Table 2, p. 46-47 (Guidance 05e Table 3-1, p. 21): SEF_CF4
 * [(kg CF4/t Al)/(AE-min/cell-day)] and F_C2F6 [t C2F6/t CF4];</li>
 * <li>Method B (overvoltage), Table 3 printed in B.7.2, p. 47 (Guidance 05e Table 3-2, p. 21-22):
 * OVC [(kg CF4/t Al)/mV] and F_C2F6. Only CWPB and SWPB are listed (OQ-AL2-14).</li>
 * </ul>
 * PFPB_MW has no Table 2 values: "The installation operator has to determine the factor by own
 * measurements. If this is technically not feasible or involves unreasonable costs, the values for
 * CWPB methodology shall be used." (Table 2 footnote (1), p. 47; OQ-AL2-13).
 */
public enum PfcTechnology {
  /** Point feed prebake, legacy (Table 2: 0,122 / 0,097). */
  PFPB_L("0.122", "0.097", null, null),
  /** Point feed prebake, modern (Table 2: 0,104 / 0,057). */
  PFPB_M("0.104", "0.057", null, null),
  /**
   * Modern Point-Fed Prebake without fully automated anode effect intervention strategies for
   * PFC emissions (2547 Annex II B.7.1 Table 2, p. 46: "–"; footnote (1), p. 47).
   */
  PFPB_MW(null, null, null, null),
  /** Centre worked prebake (Table 2: 0,143 / 0,121; Table 3: 1,16 / 0,121). */
  CWPB("0.143", "0.121", "1.16", "0.121"),
  /** Side worked prebake (Table 2: 0,233 / 0,280; Table 3: 3,65 / 0,252). */
  SWPB("0.233", "0.280", "3.65", "0.252"),
  /** Vertical stud Søderberg (Table 2: 0,058 / 0,086). */
  VSS("0.058", "0.086", null, null),
  /** Horizontal stud Søderberg (Table 2: 0,165 / 0,077). */
  HSS("0.165", "0.077", null, null);

  private final BigDecimal slopeSefCf4;
  private final BigDecimal slopeFC2f6;
  private final BigDecimal overvoltageOvc;
  private final BigDecimal overvoltageFC2f6;

  PfcTechnology(String sef, String fSlope, String ovc, String fOv) {
    this.slopeSefCf4 = sef == null ? null : new BigDecimal(sef);
    this.slopeFC2f6 = fSlope == null ? null : new BigDecimal(fSlope);
    this.overvoltageOvc = ovc == null ? null : new BigDecimal(ovc);
    this.overvoltageFC2f6 = fOv == null ? null : new BigDecimal(fOv);
  }

  /** Table 2 SEF_CF4, null if not printed. */
  public BigDecimal slopeSefCf4() {
    return slopeSefCf4;
  }

  /** Table 2 F_C2F6, null if not printed. */
  public BigDecimal slopeFC2f6() {
    return slopeFC2f6;
  }

  /** Table 3 OVC, null if not printed. */
  public BigDecimal overvoltageOvc() {
    return overvoltageOvc;
  }

  /** Table 3 F_C2F6, null if not printed. */
  public BigDecimal overvoltageFC2f6() {
    return overvoltageFC2f6;
  }

  /** Technology by enum name, null-safe. */
  public static Optional<PfcTechnology> fromCode(String code) {
    if (code == null || code.isBlank()) {
      return Optional.empty();
    }
    return Arrays.stream(values()).filter(c -> c.name().equalsIgnoreCase(code.trim())).findFirst();
  }
}
