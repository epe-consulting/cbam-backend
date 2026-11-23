package com.cbam.backend.monitoringplan.model;

/**
 * Field keys of the plan, each tied to one A.5 element (2025/2547 Annex II A.5, pp. 31-33).
 * {@code appData} = the app can hold data for this field today (prefill possible); false = the
 * app has no such data, the operator always enters it (or it comes from an earlier plan).
 */
public enum MpFieldKey {
  PLAN_DATE("plan.date", 1, true),
  PLAN_VERSION("plan.version", 1, true),

  OPERATOR_NAME("operator.name", 2, true),
  OPERATOR_REGISTRATION_NUMBER("operator.registrationNumber", 2, true),
  OPERATOR_CONTACT_PERSON("operator.contactPerson", 2, true),
  OPERATOR_COUNTRY("operator.country", 2, true),
  INSTALLATION_NAME("installation.name", 2, true),
  INSTALLATION_ADDRESS("installation.address", 2, true),
  INSTALLATION_COUNTRY("installation.country", 2, true),
  INSTALLATION_UNLOCODE("installation.unLocode", 2, true),
  INSTALLATION_COORDINATES("installation.coordinates", 2, true),
  INSTALLATION_REGISTRY_ID("installation.registryId", 2, true),
  INSTALLATION_DESCRIPTION("installation.processDescription", 2, false),

  /** Rows {cn, name, category, functionalUnit, clinkerContentPct, nitrogenContent}. */
  GOODS("goods", 3, true),
  /** Clinker content per cement good (A.5 el. 3; Art. 4(5) 2025/2547 functional unit). */
  GOODS_CLINKER_CONTENT("goods.clinkerContent", 3, true),
  /** N forms per mixed fertiliser (A.5 el. 3; Annex I 3.10.1). */
  GOODS_NITROGEN_CONTENT("goods.nitrogenContent", 3, false),

  /** Rows {key, name, type, category, routes[], method, outputs[{cn, quantity}]}. */
  PROCESSES("processes", 4, true),
  NON_CBAM_GOODS("nonCbamGoods", 5, false),
  BENCHMARKS("benchmarks", 6, false),

  METHODS_CALCULATION("methods.calculation", 7, true),
  METHODS_MEASUREMENT_SYSTEMS("methods.measurementSystems", 7, false),
  CALC_FACTORS_SAMPLING("calcFactors.sampling", 8, true),
  /** Rows {processKey, kind, name, factorSource, biomassPct}. */
  SOURCE_STREAMS("sourceStreams", 9, true),
  SOURCE_STREAM_METHODS("sourceStreams.methods", 10, true),
  MEASUREMENT_BASED("measurementBased", 11, false),
  /** All N2O sources incl. abated / unabated (Annex I 3.8.2). */
  NITRIC_ACID_N2O_SOURCES("nitricAcid.n2oSources", 11, false),
  /** Rows {processKey, method, technology, factorSource}. */
  PFC_METHOD("pfc.method", 12, true),

  BOUNDARIES_DESCRIPTION("boundaries.description", 13, false),

  /** Rows {processKey, cn, category, source, sourceProcessKey, supplierInstallation, country, data}. */
  PRECURSORS("precursors", 14, true),
  /** How the quantity of each precursor consumed is determined (Annex II E). */
  PRECURSORS_MASS_TRACKING("precursors.massTracking", 14, false),
  /** Own clinker (kiln) / purchased clinker / both (Annex I 3.3, 3.4). */
  CEMENT_CLINKER_SOURCE("cement.clinkerSource", 4, true),
  /** Kiln process emissions method A (input) / B (clinker output) (Annex II B.9.2). */
  CEMENT_KILN_METHOD("cement.kilnMethod", 10, true),
  /** SOLD / OWN_AMMONIA / OWN_OTHER / MIXED (Annex I 3.6.1; Art. 4(9)). */
  HYDROGEN_USE("hydrogen.use", 4, false),

  ZERO_RATED_FUELS("zeroRatedFuels", 15, true),
  /** {present, rows[{processKey, direction, quantityTj, method}]}. */
  HEAT_FLOWS("heatFlows", 16, true),
  HEAT_PARTNERS("heatFlows.partners", 16, false),

  /** {present, rows[{processKey, mwh}]} (A.5 el. 17). */
  ELECTRICITY_OWN_PRODUCTION("electricity.ownProduction", 17, true),
  /** (a) co-generation, (b) separate, (c) fossil / renewable, (d) exported (A.5 el. 17). */
  ELECTRICITY_OWN_PRODUCTION_DETAILS("electricity.ownProductionDetails", 17, false),
  /** Rows {processKey, mwh, source GRID|OWN_PRODUCTION|PPA|DIRECT_LINK, country}. */
  ELECTRICITY_CONSUMPTION("electricity.consumption", 17, true),
  /** DEFAULT_GRID / ACTUAL (Annex II D.4). */
  INDIRECT_METHOD("indirect.method", 18, true),
  INDIRECT_ACTUAL_EVIDENCE("indirect.actualEvidence", 18, false),
  /** True when electricity (CN 2716 00 00) is itself a good of the installation. */
  ELECTRICITY_AS_GOOD("electricity.asGood", 19, true),
  /** DEFAULT / ACTUAL for electricity imported into the EU (Annex II D.2). */
  ELECTRICITY_IMPORT_METHOD("electricityImport.method", 19, false),
  ELECTRICITY_IMPORT_EVIDENCE("electricityImport.actualEvidence", 19, false),

  /** {present, rows[{processKey, direction, gas}]}. */
  WASTE_GASES("wasteGases", 20, true),
  WASTE_GAS_PARTNERS("wasteGases.partners", 20, false),
  CCS("ccs", 21, false),
  /** CO2 received from another installation as urea input (Annex I 3.9.2). */
  UREA_CO2_RECEIVED("urea.co2Received", 21, false),

  CONTROL_QA_EQUIPMENT("control.qaEquipment", 22, false),
  CONTROL_RISK_ASSESSMENT("control.riskAssessment", 22, false),
  CONTROL_IT_QA("control.itQa", 22, false),
  CONTROL_SEGREGATION("control.segregation", 22, false),
  CONTROL_INTERNAL_REVIEW("control.internalReview", 22, false),
  CONTROL_CORRECTIONS("control.corrections", 22, false),
  CONTROL_OUTSOURCED("control.outsourced", 22, false),
  CONTROL_RECORDS("control.records", 22, false);

  private final String key;
  private final int element;
  private final boolean appData;

  MpFieldKey(String key, int element, boolean appData) {
    this.key = key;
    this.element = element;
    this.appData = appData;
  }

  public String key() {
    return key;
  }

  public MpElement element() {
    return MpElement.of(element);
  }

  public boolean appData() {
    return appData;
  }

  public static MpFieldKey ofKey(String key) {
    for (MpFieldKey k : values()) {
      if (k.key.equals(key)) {
        return k;
      }
    }
    return null;
  }
}
