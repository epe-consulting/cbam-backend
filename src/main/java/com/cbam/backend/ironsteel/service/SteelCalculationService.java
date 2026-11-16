package com.cbam.backend.ironsteel.service;

import com.cbam.backend.defaultvalue.service.CbamDefaultValueService;
import com.cbam.backend.defaultvalue.service.DefaultValueResult;
import com.cbam.backend.ironsteel.model.DefaultPathResult;
import com.cbam.backend.ironsteel.model.FuelStream;
import com.cbam.backend.ironsteel.model.MassBalanceStream;
import com.cbam.backend.ironsteel.model.PrecursorContribution;
import com.cbam.backend.ironsteel.model.PrecursorInput;
import com.cbam.backend.ironsteel.model.ProductionProcess;
import com.cbam.backend.ironsteel.model.SeeResult;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.stereotype.Service;

/**
 * Embedded-emission calculations for the CBAM "Iron and steel" sector (definitive period).
 *
 * <p>All methods are side-effect free; only {@link #defaultPath} reads reference data.
 * Units: emissions in t CO2e, specific values in t CO2e per t of good. Equation numbers refer
 * to Implementing Regulation (EU) 2025/2547 (docs/cbam-sources/OJ-L-202502547.pdf).
 * Aluminium calculations do not use this class.
 */
@Service
public class SteelCalculationService {

  /** Ratio f of molar masses CO2/C = 3,664 t CO2/t C (2025/2547 Annex II B.3.1.1, Eq. 9). */
  public static final BigDecimal F_CO2_PER_C = new BigDecimal("3.664");

  /** Standard Corr_eta for exported waste gas (2025/2547 Annex III A.2.3, Eq. 54). */
  public static final BigDecimal WASTE_GAS_CORR_ETA = new BigDecimal("0.667");

  /** GJ (or TJ/Gg) to TJ/t conversion: 1 TJ/Gg = 1 GJ/t = 0,001 TJ/t. */
  private static final BigDecimal THOUSAND = new BigDecimal("1000");

  private static final MathContext MC = new MathContext(20, RoundingMode.HALF_UP);

  /**
   * Standard EF of natural gas used for waste gas corrections, 56,1 t CO2/TJ (2547 Annex II G
   * Table 1, p. 62; Annex III A.2.3 Equations 53/54, p. 69). Also the cap for waste gas EFs in
   * heat/electricity fuel mixes (Annex III A.2.2, p. 68).
   */
  public static final BigDecimal EF_NATURAL_GAS = new BigDecimal("56.1");

  /** Standard boiler efficiency 0,90 (2547 Annex III A.2.2 p. 69, A.3 p. 71). */
  public static final BigDecimal BOILER_ETA_STD = new BigDecimal("0.90");

  /** Standard CHP reference efficiency for heat, 0,55 (2547 Annex III A.2.2 p. 67). */
  public static final BigDecimal CHP_ETA_REF_HEAT = new BigDecimal("0.55");

  /** Standard CHP reference efficiency for electricity, 0,25 (2547 Annex III A.2.2 p. 67). */
  public static final BigDecimal CHP_ETA_REF_EL = new BigDecimal("0.25");

  private final CbamDefaultValueService defaultValueService;
  private final SteelCountryService countryService;

  /** Creates the service; the lookup services are used by default path and origin rules. */
  public SteelCalculationService(CbamDefaultValueService defaultValueService,
      SteelCountryService countryService) {
    this.defaultValueService = defaultValueService;
    this.countryService = countryService;
  }

  // ------------------------------------------------------------------ combustion

  /**
   * Combustion emissions Em = AD x EF x OF with AD = FQ x NCV and EF = EF_pre x (1 - BF)
   * (Equations 5, 6 and 10) in t CO2.
   */
  public BigDecimal combustionEmissions(FuelStream fuel) {
    BigDecimal of = orDefault(fuel.oxidationFactor(), BigDecimal.ONE);
    BigDecimal bf = orDefault(fuel.biomassFraction(), BigDecimal.ZERO);
    BigDecimal activityTj = required(fuel.quantity(), "fuel quantity")
        .multiply(required(fuel.ncv(), "NCV"), MC);
    BigDecimal ef = required(fuel.emissionFactor(), "emission factor")
        .multiply(BigDecimal.ONE.subtract(bf), MC);
    return activityTj.multiply(ef, MC).multiply(of, MC);
  }

  /** Sum of {@link #combustionEmissions(FuelStream)} over all fuel streams [t CO2]. */
  public BigDecimal combustionEmissions(List<FuelStream> fuels) {
    return fuels.stream().map(this::combustionEmissions).reduce(BigDecimal.ZERO, BigDecimal::add);
  }

  /**
   * Combustion emissions from an energy quantity: energy [TJ] x EF [t CO2/TJ] (OF = 1).
   */
  public BigDecimal combustionEmissionsFromEnergy(BigDecimal energyTj, BigDecimal efPerTj) {
    return required(energyTj, "energy").multiply(required(efPerTj, "emission factor"), MC);
  }

  /**
   * Converts an NCV given in TJ/Gg (= GJ/t, unit of 2025/2547 Annex II G Tables 1 and 2) to
   * TJ/t as used in Equation 6.
   */
  public BigDecimal ncvTjPerGgToTjPerTonne(BigDecimal ncvTjPerGg) {
    return required(ncvTjPerGg, "NCV").divide(THOUSAND, MC);
  }

  // ---------------------------------------------------------------- mass balance

  /**
   * Mass balance emissions of one stream: Em = f x AD x CC x (1 - BF), AD negative for
   * outputs (Equations 12 and 15) [t CO2].
   */
  public BigDecimal massBalanceEmissions(MassBalanceStream stream) {
    BigDecimal ad = required(stream.quantity(), "activity data").abs();
    if (stream.output()) {
      ad = ad.negate();
    }
    BigDecimal cc = required(stream.carbonContent(), "carbon content")
        .multiply(BigDecimal.ONE.subtract(orDefault(stream.biomassFraction(), BigDecimal.ZERO)),
            MC);
    return F_CO2_PER_C.multiply(ad, MC).multiply(cc, MC);
  }

  /** Net mass balance emissions over all input and output streams [t CO2]. */
  public BigDecimal massBalanceEmissions(List<MassBalanceStream> streams) {
    return streams.stream().map(this::massBalanceEmissions)
        .reduce(BigDecimal.ZERO, BigDecimal::add);
  }

  /** Carbon content from an EF in t CO2/TJ: CC = EF x NCV / f (Equation 13), NCV in TJ/t. */
  public BigDecimal carbonContentFromEfPerTj(BigDecimal efPerTj, BigDecimal ncvTjPerTonne) {
    return required(efPerTj, "EF").multiply(required(ncvTjPerTonne, "NCV"), MC)
        .divide(F_CO2_PER_C, MC);
  }

  /** Carbon content from an EF in t CO2/t: CC = EF / f (Equation 14). */
  public BigDecimal carbonContentFromEfPerTonne(BigDecimal efPerTonne) {
    return required(efPerTonne, "EF").divide(F_CO2_PER_C, MC);
  }

  // --------------------------------------------------------- process / carbonates

  /**
   * Process emissions Em = AD x EF x CF (Equation 11), e.g. carbonates (Method A, Table 3),
   * oxides (Method B, Table 4) or iron/steel process materials (Table 5) [t CO2].
   *
   * @param conversionFactor CF; null means the conservative value 1
   */
  public BigDecimal processEmissions(BigDecimal activityData, BigDecimal emissionFactor,
      BigDecimal conversionFactor) {
    return required(activityData, "activity data")
        .multiply(required(emissionFactor, "emission factor"), MC)
        .multiply(orDefault(conversionFactor, BigDecimal.ONE), MC);
  }

  /** Carbonate emissions AD x EF with CF = 1 [t CO2]. */
  public BigDecimal carbonateEmissions(BigDecimal activityData, BigDecimal emissionFactor) {
    return processEmissions(activityData, emissionFactor, null);
  }

  // ------------------------------------------------- attribution to the process

  /** Emissions of imported measurable heat Em_H,imp = Q_imp [TJ] x EF_heat (Equation 52). */
  public BigDecimal heatImportEmissions(BigDecimal heatTj, BigDecimal efHeatPerTj) {
    return required(heatTj, "heat").multiply(required(efHeatPerTj, "EF heat"), MC);
  }

  /** Imported waste gas correction WG_corr,imp = V x NCV x EF_NG (Equation 53). */
  public BigDecimal wasteGasImportCorrection(BigDecimal volume, BigDecimal ncv,
      BigDecimal efNaturalGas) {
    return required(volume, "volume").multiply(required(ncv, "NCV"), MC)
        .multiply(required(efNaturalGas, "EF natural gas"), MC);
  }

  /**
   * Exported waste gas correction WG_corr,exp = V x NCV x EF_NG x Corr_eta (Equation 54).
   *
   * @param corrEta null means the standard value 0,667
   */
  public BigDecimal wasteGasExportCorrection(BigDecimal volume, BigDecimal ncv,
      BigDecimal efNaturalGas, BigDecimal corrEta) {
    return wasteGasImportCorrection(volume, ncv, efNaturalGas)
        .multiply(orDefault(corrEta, WASTE_GAS_CORR_ETA), MC);
  }

  /**
   * Attributed direct emissions of a production process (Equation 55):
   * AttrEm = DirEm + Em_H,imp - Em_H,exp + WG_corr,imp - WG_corr,exp - Em_el,prod,
   * set to zero if negative. Null terms count as zero.
   */
  public BigDecimal attributedDirectEmissions(BigDecimal directlyAttributable,
      BigDecimal heatImported, BigDecimal heatExported, BigDecimal wasteGasImported,
      BigDecimal wasteGasExported, BigDecimal electricityProduced) {
    BigDecimal result = zeroIfNull(directlyAttributable)
        .add(zeroIfNull(heatImported))
        .subtract(zeroIfNull(heatExported))
        .add(zeroIfNull(wasteGasImported))
        .subtract(zeroIfNull(wasteGasExported))
        .subtract(zeroIfNull(electricityProduced));
    return result.signum() < 0 ? BigDecimal.ZERO : result;
  }

  // ------------------------------------------------------------------------ SEE

  /** Specific mass consumption m_i = M_i / AL_g (Equation 61). */
  public BigDecimal specificMassConsumption(BigDecimal precursorMass, BigDecimal activityLevel) {
    return required(precursorMass, "precursor mass").divide(positive(activityLevel), MC);
  }

  /**
   * Indirect emissions of electricity consumption: AttrEm_indir = E_el [MWh] x EF_el
   * [t CO2e/MWh] (Equations 35 and 56). Only relevant for sintered ore (CBAM-R Art. 7(1)).
   */
  public BigDecimal indirectEmissions(BigDecimal electricityMwh, BigDecimal efPerMwh) {
    return required(electricityMwh, "electricity").multiply(required(efPerMwh, "EF el"), MC);
  }

  /**
   * Combines attributed emissions and resolved precursors into SEE (Equations 59 to 63):
   * SEE_dir = (AttrEm_dir + sum M_i SEE_i,dir) / AL, SEE_indir likewise.
   */
  public SeeResult combine(BigDecimal attributedDirect, BigDecimal attributedIndirect,
      BigDecimal activityLevel, List<PrecursorContribution> precursors) {
    BigDecimal al = positive(activityLevel);
    BigDecimal dir = zeroIfNull(attributedDirect);
    BigDecimal indir = zeroIfNull(attributedIndirect);
    BigDecimal eeDir = BigDecimal.ZERO;
    BigDecimal eeIndir = BigDecimal.ZERO;
    for (PrecursorContribution p : precursors) {
      BigDecimal m = required(p.mass(), "precursor mass");
      eeDir = eeDir.add(m.multiply(zeroIfNull(p.seeDirect()), MC), MC);
      eeIndir = eeIndir.add(m.multiply(zeroIfNull(p.seeIndirect()), MC), MC);
    }
    return new SeeResult(dir, indir, al, dir.divide(al, MC), indir.divide(al, MC), eeDir, eeIndir,
        dir.add(eeDir, MC).divide(al, MC), indir.add(eeIndir, MC).divide(al, MC));
  }

  /**
   * Specific embedded emissions of (complex) goods (Equations 59 to 63), direct and indirect.
   * Precursors with their own production process are calculated first (recursively, with
   * cycle detection); precursors originating in the Union or a CBAM-R Annex III exempt
   * country/territory count as zero (2547 Annex III B, p. 72).
   *
   * @throws SteelCalculationException IS_E_PRECURSOR_CYCLE if a process is its own precursor
   */
  public SeeResult specificEmbeddedEmissions(ProductionProcess process) {
    return see(process, Collections.newSetFromMap(new IdentityHashMap<>()));
  }

  private SeeResult see(ProductionProcess process, Set<ProductionProcess> onPath) {
    if (!onPath.add(process)) {
      throw new SteelCalculationException("IS_E_PRECURSOR_CYCLE",
          "Precursor cycle at process " + process.name());
    }
    BigDecimal al = positive(process.activityLevel());
    List<PrecursorContribution> resolved = new ArrayList<>();
    for (PrecursorInput p : process.precursors()) {
      BigDecimal mass = p.mass() != null
          ? p.mass()
          : required(p.specificMass(), "precursor mass or specific mass").multiply(al, MC);
      if (p.producedBy() != null) {
        SeeResult sub = see(p.producedBy(), onPath);
        resolved.add(new PrecursorContribution(mass, sub.seeDirect(), sub.seeIndirect()));
      } else if (countryService != null && countryService.isZeroRatedOrigin(p.originCountry())) {
        resolved.add(new PrecursorContribution(mass, BigDecimal.ZERO, BigDecimal.ZERO));
      } else {
        resolved.add(new PrecursorContribution(mass,
            required(p.seeDirect(), "SEE of precursor " + p.name()),
            zeroIfNull(p.seeIndirect())));
      }
    }
    onPath.remove(process);
    return combine(process.attributedEmissions(), process.attributedIndirectEmissions(), al,
        resolved);
  }

  // ------------------------------------------------------------------- heat EF

  /** EF of heat from a fuel mix: EF_mix / eta (2547 Annex III A.2.2, Equation 44). */
  public BigDecimal heatEfFromFuelMix(BigDecimal efMix, BigDecimal eta) {
    return required(efMix, "EF mix").divide(fraction(eta, "eta"), MC);
  }

  /**
   * EF of heat from CHP (2547 Annex III A.2.2, Equations 46-51): F_heat =
   * (eta_heat/eta_ref,heat) / (eta_heat/eta_ref,heat + eta_el/eta_ref,el) with eta_heat =
   * Q_net/E_in and eta_el = E_el/E_in; EF_heat = Em_CHP x F_heat / Q_net.
   */
  public BigDecimal heatEfFromChp(BigDecimal emChp, BigDecimal netHeatTj, BigDecimal electricityTj,
      BigDecimal inputTj, BigDecimal etaRefHeat, BigDecimal etaRefEl) {
    BigDecimal ein = required(inputTj, "E_in");
    BigDecimal q = required(netHeatTj, "Q_net");
    BigDecimal etaHeat = q.divide(ein, MC);
    BigDecimal etaEl = required(electricityTj, "E_el").divide(ein, MC);
    BigDecimal h = etaHeat.divide(orDefault(etaRefHeat, CHP_ETA_REF_HEAT), MC);
    BigDecimal e = etaEl.divide(orDefault(etaRefEl, CHP_ETA_REF_EL), MC);
    BigDecimal heatShare = h.divide(h.add(e, MC), MC);
    return required(emChp, "Em_CHP").multiply(heatShare, MC).divide(q, MC);
  }

  /** Standard heat EF: EF of the fuel / 0,90 boiler efficiency (2547 Annex III A.2.2 p. 69). */
  public BigDecimal heatEfStandard(BigDecimal fuelEfPerTj) {
    return required(fuelEfPerTj, "EF fuel").divide(BOILER_ETA_STD, MC);
  }

  // ---------------------------------------------------------------- default path

  /** Embedded emissions with a default value: quantity [t] x default value [t CO2e/t]. */
  public BigDecimal defaultPathEmissions(BigDecimal quantity, BigDecimal defaultValue) {
    return required(quantity, "quantity").multiply(required(defaultValue, "default value"), MC);
  }

  /**
   * Default path for imported goods: quantity x default value of 2025/2621 Annex I for
   * (CN code, country of origin, reporting year), including the mark-up of that year, with
   * fallback to 'Other countries and territories'.
   */
  public Optional<DefaultPathResult> defaultPath(BigDecimal quantity, String cnCode,
      String country, int reportingYear) {
    return defaultValueService.getDefault(cnCode, country, reportingYear)
        .map(dv -> toDefaultPath(quantity, dv));
  }

  /**
   * Default path for a precursor whose country of production is unknown (2025/2621 Annex IV).
   */
  public Optional<DefaultPathResult> defaultPathUnknownOrigin(BigDecimal quantity, String cnCode,
      int reportingYear) {
    return defaultValueService.getUnknownOriginPrecursorDefault(cnCode, reportingYear)
        .map(dv -> toDefaultPath(quantity, dv));
  }

  private DefaultPathResult toDefaultPath(BigDecimal quantity, DefaultValueResult dv) {
    return new DefaultPathResult(dv, quantity, defaultPathEmissions(quantity, dv.valueForYear()));
  }

  // --------------------------------------------------------------------- helpers

  private static BigDecimal orDefault(BigDecimal value, BigDecimal fallback) {
    return value != null ? value : fallback;
  }

  private static BigDecimal zeroIfNull(BigDecimal value) {
    return value != null ? value : BigDecimal.ZERO;
  }

  private static BigDecimal required(BigDecimal value, String name) {
    if (value == null) {
      throw new IllegalArgumentException(name + " is required");
    }
    return value;
  }

  private static BigDecimal fraction(BigDecimal value, String name) {
    if (value == null || value.signum() <= 0 || value.compareTo(BigDecimal.ONE) > 0) {
      throw new SteelCalculationException("IS_E_FACTOR_RANGE", name + " must be in (0, 1]");
    }
    return value;
  }

  private static BigDecimal positive(BigDecimal activityLevel) {
    if (activityLevel == null || activityLevel.signum() <= 0) {
      throw new SteelCalculationException("IS_E_QTY", "Activity level must be > 0");
    }
    return activityLevel;
  }
}
