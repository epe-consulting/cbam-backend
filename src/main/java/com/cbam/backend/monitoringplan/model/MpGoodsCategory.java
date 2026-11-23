package com.cbam.backend.monitoringplan.model;

/**
 * Aggregated goods categories of Implementing Regulation (EU) 2025/2547, Annex I, point 2, Table 1
 * (pp. 15-18), with the greenhouse gases of that table and the Annex I point 3 section that defines
 * the system boundary (pp. 18-26).
 */
public enum MpGoodsCategory {
  CALCINED_CLAY(MpSector.CEMENT, "Calcined clay", "3.2", false, false),
  CEMENT_CLINKER(MpSector.CEMENT, "Cement clinker", "3.3", false, false),
  CEMENT(MpSector.CEMENT, "Cement", "3.4", false, false),
  ALUMINOUS_CEMENT(MpSector.CEMENT, "Aluminous cement", "3.5", false, false),
  HYDROGEN(MpSector.HYDROGEN, "Hydrogen", "3.6", false, false),
  AMMONIA(MpSector.FERTILISERS, "Ammonia", "3.7", false, false),
  /** Table 1: "Carbon dioxide and nitrous oxide". */
  NITRIC_ACID(MpSector.FERTILISERS, "Nitric acid", "3.8", true, false),
  UREA(MpSector.FERTILISERS, "Urea", "3.9", false, false),
  /** Table 1: "Carbon dioxide and nitrous oxide". */
  MIXED_FERTILISERS(MpSector.FERTILISERS, "Mixed fertilisers", "3.10", true, false),
  SINTERED_ORE(MpSector.IRON_STEEL, "Sintered Ore", "3.11", false, false),
  FEMN(MpSector.IRON_STEEL, "FeMn", "3.12", false, false),
  FECR(MpSector.IRON_STEEL, "FeCr", "3.12", false, false),
  FENI(MpSector.IRON_STEEL, "FeNi", "3.12", false, false),
  PIG_IRON(MpSector.IRON_STEEL, "Pig Iron", "3.13", false, false),
  DRI(MpSector.IRON_STEEL, "DRI", "3.14", false, false),
  CRUDE_STEEL(MpSector.IRON_STEEL, "Crude steel", "3.15", false, false),
  IRON_STEEL_PRODUCTS(MpSector.IRON_STEEL, "Iron or steel products", "3.16", false, false),
  /** Table 1: "Carbon dioxide and perfluorocarbons". */
  UNWROUGHT_ALUMINIUM(MpSector.ALUMINIUM, "Unwrought aluminium", "3.17", false, true),
  /** Table 1: "Carbon dioxide and perfluorocarbons". */
  ALUMINIUM_PRODUCTS(MpSector.ALUMINIUM, "Aluminium products", "3.18", false, true),
  ELECTRICITY(MpSector.ELECTRICITY, "Electricity", "3.19", false, false);

  private final MpSector sector;
  private final String englishName;
  private final String annexIPoint;
  private final boolean n2o;
  private final boolean pfc;

  MpGoodsCategory(MpSector sector, String englishName, String annexIPoint, boolean n2o,
      boolean pfc) {
    this.sector = sector;
    this.englishName = englishName;
    this.annexIPoint = annexIPoint;
    this.n2o = n2o;
    this.pfc = pfc;
  }

  public MpSector sector() {
    return sector;
  }

  /** Name as printed in Table 1 (used in the English plan document). */
  public String englishName() {
    return englishName;
  }

  /** Section of 2025/2547 Annex I point 3 with the system boundary. */
  public String annexIPoint() {
    return annexIPoint;
  }

  /** True when Table 1 lists nitrous oxide for this category. */
  public boolean n2o() {
    return n2o;
  }

  /** True when Table 1 lists perfluorocarbons for this category. */
  public boolean pfc() {
    return pfc;
  }

  /** Lenient parse of calculator category codes (e.g. "CRUDE_STEEL"); null if unknown. */
  public static MpGoodsCategory parse(String code) {
    if (code == null || code.isBlank()) {
      return null;
    }
    try {
      return valueOf(code.trim().toUpperCase());
    } catch (IllegalArgumentException e) {
      return null;
    }
  }
}
