package com.cbam.backend.cement.service;

/**
 * Calculation error carrying one of the CE_E_* codes of docs/cement-implementation-spec.md §7.
 */
public class CementCalculationException extends IllegalArgumentException {

  private static final long serialVersionUID = 1L;

  private final String code;

  /** Creates the exception. */
  public CementCalculationException(String code, String message) {
    super(message);
    this.code = code;
  }

  public String getCode() {
    return code;
  }
}
