package com.cbam.backend.calculation_result.service;

import com.cbam.backend.common.exceptions.BadRequestException;

/**
 * Thrown when an emission factor from table emission_factors does not have the unit the
 * aluminium formulas expect (nominator "kgCO2e"; the formulas divide by 1000 to get t CO2e).
 * The computation is aborted instead of storing a result in the wrong unit.
 */
public class EmissionFactorUnitException extends BadRequestException {

    public EmissionFactorUnitException(String message) {
        super(message);
    }
}
