package com.cbam.backend.monitoringplan.model;

/**
 * Production routes used for question branching. Sources (docs/cbam-sources):
 * <ul>
 *   <li>MA = Implementing Regulation (EU) 2025/2547 (OJ-L-202502547.pdf), Annex I point 3, pp. 18-26.</li>
 *   <li>G05b = Guidance 05b Hydrogen (Guidance-05b-Sector-hydrogen.pdf), section 2.3.3.3-2.3.3.4, pp. 13-14:
 *       water electrolysis and chlor-alkali electrolysis are not listed in MA 3.6.2 and follow the
 *       cross-sectoral rules of MA 3.1 plus MA 3.6.1.</li>
 * </ul>
 * Steel and aluminium codes are the existing calculator codes (docs/steel-api-contract.md §2.2,
 * docs/aluminium2-implementation-spec.md §4.4), so calculator answers map one to one.
 */
public enum MpRoute {
  // Cement (MA 3.2-3.5)
  CLAY_CALCINATION(MpGoodsCategory.CALCINED_CLAY, "MA Annex I 3.2.2"),
  /** Own clinker production in a kiln (MA 3.3.2 + Annex II B.9.2). */
  CLINKER_KILN(MpGoodsCategory.CEMENT_CLINKER, "MA Annex I 3.3.2"),
  /** Cement grinding / drying (MA 3.4.2). Clinker may be own or purchased (precursor). */
  CEMENT_GRINDING(MpGoodsCategory.CEMENT, "MA Annex I 3.4.2"),
  ALUMINOUS_CEMENT_PRODUCTION(MpGoodsCategory.ALUMINOUS_CEMENT, "MA Annex I 3.5.2"),

  // Hydrogen (MA 3.6; G05b)
  H2_STEAM_REFORMING_POX(MpGoodsCategory.HYDROGEN, "MA Annex I 3.6.2.1"),
  H2_STEAM_CRACKING(MpGoodsCategory.HYDROGEN, "MA Annex I 3.6.2.2"),
  H2_WATER_ELECTROLYSIS(MpGoodsCategory.HYDROGEN, "MA Annex I 3.1 + 3.6.1; G05b 2.3.3.3, p. 13"),
  H2_CHLOR_ALKALI(MpGoodsCategory.HYDROGEN, "MA Annex I 3.1 + 3.6.1; G05b 2.3.3.4, pp. 13-14"),

  // Fertilisers (MA 3.7-3.10)
  NH3_HB_REFORMING(MpGoodsCategory.AMMONIA, "MA Annex I 3.7.2.1"),
  NH3_HB_GASIFICATION(MpGoodsCategory.AMMONIA, "MA Annex I 3.7.2.2"),
  NITRIC_ACID_PRODUCTION(MpGoodsCategory.NITRIC_ACID, "MA Annex I 3.8.2"),
  UREA_PRODUCTION(MpGoodsCategory.UREA, "MA Annex I 3.9.2"),
  MIXED_FERTILISER_PRODUCTION(MpGoodsCategory.MIXED_FERTILISERS, "MA Annex I 3.10.2"),

  // Iron and steel (MA 3.11-3.16; codes of the steel calculator)
  SINTERING(MpGoodsCategory.SINTERED_ORE, "MA Annex I 3.11"),
  PELLETISATION(MpGoodsCategory.SINTERED_ORE, "MA Annex I 3.11"),
  EAF_SMELTING(null, "MA Annex I 3.12 (FeMn, FeCr, FeNi)"),
  BLAST_FURNACE(MpGoodsCategory.PIG_IRON, "MA Annex I 3.13.2.1"),
  SMELTING_REDUCTION(MpGoodsCategory.PIG_IRON, "MA Annex I 3.13.2.2"),
  DIRECT_REDUCTION(MpGoodsCategory.DRI, "MA Annex I 3.14.2"),
  BOF(MpGoodsCategory.CRUDE_STEEL, "MA Annex I 3.15.2.1"),
  EAF(MpGoodsCategory.CRUDE_STEEL, "MA Annex I 3.15.2.2"),
  FORMING(MpGoodsCategory.IRON_STEEL_PRODUCTS, "MA Annex I 3.16.2"),

  // Aluminium (MA 3.17-3.18; codes of the Aluminium II calculator)
  PRIMARY_SMELTING(MpGoodsCategory.UNWROUGHT_ALUMINIUM, "MA Annex I 3.17.2.1"),
  SECONDARY_MELTING(MpGoodsCategory.UNWROUGHT_ALUMINIUM, "MA Annex I 3.17.2.2"),
  /** Downstream processing to aluminium products (MA 3.18.2); no route code in the calculator. */
  ALUMINIUM_PRODUCTS_PROCESSING(MpGoodsCategory.ALUMINIUM_PRODUCTS, "MA Annex I 3.18.2"),

  // Electricity (MA 3.19)
  ELECTRICITY_GENERATION(MpGoodsCategory.ELECTRICITY, "MA Annex I 3.19.2");

  private final MpGoodsCategory category;
  private final String source;

  MpRoute(MpGoodsCategory category, String source) {
    this.category = category;
    this.source = source;
  }

  /** Category the route produces; null when it depends on the product (EAF_SMELTING). */
  public MpGoodsCategory category() {
    return category;
  }

  public String source() {
    return source;
  }

  public static MpRoute parse(String code) {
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
