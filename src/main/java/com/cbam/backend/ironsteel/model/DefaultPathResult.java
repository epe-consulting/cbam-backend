package com.cbam.backend.ironsteel.model;

import com.cbam.backend.defaultvalue.service.DefaultValueResult;
import java.math.BigDecimal;

/**
 * Embedded emissions of imported goods determined with default values.
 *
 * @param defaultValue resolved default value (incl. mark-up of the reporting year)
 * @param quantity quantity of goods [t]
 * @param embeddedEmissions quantity x default value [t CO2e]
 */
public record DefaultPathResult(
    DefaultValueResult defaultValue,
    BigDecimal quantity,
    BigDecimal embeddedEmissions) {
}
