package com.cbam.backend.ironsteel.service;

/**
 * Calculation error carrying one of the spec §7 error codes (IS_E_*).
 */
public class SteelCalculationException extends IllegalArgumentException {

  private static final long serialVersionUID = 1L;

  private final String code;

  /** Creates the exception. */
  public SteelCalculationException(String code, String message) {
    super(message);
    this.code = code;
  }

  public String getCode() {
    return code;
  }
}
