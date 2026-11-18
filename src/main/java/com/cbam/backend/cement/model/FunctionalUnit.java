package com.cbam.backend.cement.model;

/**
 * Functional unit of a cement good (Implementing Regulation (EU) 2025/2547 Art. 4(5), p. 7).
 */
public enum FunctionalUnit {
  /**
   * Tonnes of clinker contained in the goods: CN 2523 10 00, 2523 21 00, 2523 29 00, 2523 90 00
   * (2547 Art. 4(5), p. 7).
   */
  CLINKER_CONTENT,
  /** Tonnes of goods: CN 2507 00 80 (80) and 2523 30 00 (2547 Art. 4(2), p. 7; G05a p. 18). */
  TONNE_GOOD
}
