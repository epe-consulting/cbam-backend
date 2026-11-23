package com.cbam.backend.aluminium2.service;

/**
 * Calculation error carrying one of the AL2_E_* codes of docs/aluminium2-implementation-spec.md
 * §7.
 */
public class Al2CalculationException extends IllegalArgumentException {

  private static final long serialVersionUID = 1L;

  private final String code;

  /** Creates the exception. */
  public Al2CalculationException(String code, String message) {
    super(message);
    this.code = code;
  }

  public String getCode() {
    return code;
  }
}
