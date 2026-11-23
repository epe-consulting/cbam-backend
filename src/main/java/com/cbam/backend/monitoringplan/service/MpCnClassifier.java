package com.cbam.backend.monitoringplan.service;

import com.cbam.backend.monitoringplan.model.MpGoodsCategory;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * CN code checks for the monitoring plan.
 *
 * <p>Category mapping: Implementing Regulation (EU) 2025/2547, Annex I, point 2, Table 1
 * "Mapping of CN codes to aggregated goods categories" (docs/cbam-sources/OJ-L-202502547.pdf,
 * pp. 15-18). Longest matching prefix wins (e.g. 3102 10 = Urea before 3102 = Mixed fertilisers).
 *
 * <p>Direct-only goods: Regulation (EU) 2023/956, Annex II "List of goods for which only direct
 * emissions are to be taken into account" (docs/cbam-sources/
 * CELEX-02023R0956-20251020-CBAM-Regulation-consolidated.pdf, pp. 49-51). CN 2601 12 00 (sintered
 * ore), cement and fertilisers are not in Annex II, so their indirect emissions count.
 */
public final class MpCnClassifier {

  /** Prefixes (digits) of Table 1, 2025/2547 Annex I point 2, pp. 15-18. */
  private static final Map<String, MpGoodsCategory> TABLE_1 = new LinkedHashMap<>();

  /** Table 1, p. 15: "3105 ... Except: 3105 60 00". */
  private static final List<String> TABLE_1_EXCLUDED = List.of("31056000");

  /** Prefixes (digits) of Reg. 2023/956 Annex II (consolidated pp. 49-51). */
  private static final List<String> ANNEX_II_DIRECT_ONLY = List.of(
      "72", "7301", "7302", "730300", "7304", "7305", "7306", "7307", "7308", "730900", "7310",
      "731100", "7318", "7326",
      "7601", "7603", "7604", "7605", "7606", "7607", "7608", "76090000", "7610", "76110000",
      "7612", "76130000", "7614", "7616",
      "28041000", "27160000");

  /** Exceptions under "72 – Iron and steel" in Reg. 2023/956 Annex II (consolidated p. 49). */
  private static final List<String> ANNEX_II_72_EXCEPTIONS = List.of(
      "72022", "72023000", "72025000", "72027000", "72028000", "72029100", "72029200",
      "72029300", "720299", "7204");

  static {
    // Cement (p. 15)
    TABLE_1.put("25070080", MpGoodsCategory.CALCINED_CLAY);
    TABLE_1.put("25231000", MpGoodsCategory.CEMENT_CLINKER);
    TABLE_1.put("25232100", MpGoodsCategory.CEMENT);
    TABLE_1.put("25232900", MpGoodsCategory.CEMENT);
    TABLE_1.put("25239000", MpGoodsCategory.CEMENT);
    TABLE_1.put("25233000", MpGoodsCategory.ALUMINOUS_CEMENT);
    // Electricity (p. 15)
    TABLE_1.put("27160000", MpGoodsCategory.ELECTRICITY);
    // Fertiliser (p. 15)
    TABLE_1.put("28080000", MpGoodsCategory.NITRIC_ACID);
    TABLE_1.put("310210", MpGoodsCategory.UREA);
    TABLE_1.put("2814", MpGoodsCategory.AMMONIA);
    TABLE_1.put("28342100", MpGoodsCategory.MIXED_FERTILISERS);
    TABLE_1.put("3102", MpGoodsCategory.MIXED_FERTILISERS);
    TABLE_1.put("3105", MpGoodsCategory.MIXED_FERTILISERS);
    // Iron and steel (pp. 15-17)
    TABLE_1.put("26011200", MpGoodsCategory.SINTERED_ORE);
    TABLE_1.put("7201", MpGoodsCategory.PIG_IRON);
    TABLE_1.put("72021", MpGoodsCategory.FEMN);
    TABLE_1.put("72024", MpGoodsCategory.FECR);
    TABLE_1.put("72026", MpGoodsCategory.FENI);
    TABLE_1.put("7203", MpGoodsCategory.DRI);
    for (String h : List.of("7206", "7207", "7218", "7224")) {
      TABLE_1.put(h, MpGoodsCategory.CRUDE_STEEL);
    }
    // 7205: "Some products under 7205 ... may be covered here [Pig Iron]" (p. 15) and
    // "7205 ... (if not covered under category pig iron)" (p. 16) -> Iron or steel products by
    // default; MpCnClassifier.isAmbiguous flags it for confirmation.
    for (String h : List.of("7205", "7208", "7209", "7210", "7211", "7212", "7213", "7214",
        "7215", "7216", "7217", "7219", "7220", "7221", "7222", "7223", "7225", "7226", "7227",
        "7228", "7229", "7301", "7302", "7303", "7304", "7305", "7306", "7307", "7308", "7309",
        "7310", "7311", "7318", "7326")) {
      TABLE_1.put(h, MpGoodsCategory.IRON_STEEL_PRODUCTS);
    }
    // Aluminium (pp. 17-18)
    TABLE_1.put("7601", MpGoodsCategory.UNWROUGHT_ALUMINIUM);
    for (String h : List.of("7603", "7604", "7605", "7606", "7607", "7608", "76090000", "7610",
        "76110000", "7612", "76130000", "7614", "7616")) {
      TABLE_1.put(h, MpGoodsCategory.ALUMINIUM_PRODUCTS);
    }
    // Chemicals (p. 18)
    TABLE_1.put("28041000", MpGoodsCategory.HYDROGEN);
  }

  private MpCnClassifier() {
  }

  /** Digits of a CN code ("2601 12 00" -> "26011200"). */
  public static String digits(String cn) {
    return cn == null ? "" : cn.replaceAll("[^0-9]", "");
  }

  /** Aggregated goods category per Table 1, or empty if the CN code is not a CBAM good. */
  public static Optional<MpGoodsCategory> category(String cn) {
    String d = digits(cn);
    if (d.length() < 4) {
      return Optional.empty();
    }
    for (String ex : TABLE_1_EXCLUDED) {
      if (d.startsWith(ex)) {
        return Optional.empty();
      }
    }
    MpGoodsCategory best = null;
    int bestLen = 0;
    for (Map.Entry<String, MpGoodsCategory> e : TABLE_1.entrySet()) {
      if (d.startsWith(e.getKey()) && e.getKey().length() > bestLen) {
        best = e.getValue();
        bestLen = e.getKey().length();
      }
    }
    return Optional.ofNullable(best);
  }

  /**
   * Functional unit per Implementing Regulation (EU) 2025/2547 Art. 4(2)-(5) (p. 7):
   * t (default, (2)); kWh for electricity ((3)); kg N for 2808 00 00, 2814, 3105 ((4)(a));
   * supplementary unit of Reg. (EEC) No 2658/87 for other fertilisers ((4)(b), that regulation is
   * not in docs/cbam-sources); t clinker for 2523 10 00, 2523 21 00, 2523 29 00, 2523 90 00 ((5)).
   */
  public static String functionalUnit(String cn) {
    String d = digits(cn);
    if (d.startsWith("27160000")) {
      return "kWh";
    }
    if (d.startsWith("28080000") || d.startsWith("2814") || d.startsWith("3105")) {
      return "kg N";
    }
    Optional<MpGoodsCategory> c = category(cn);
    if (c.isPresent() && c.get() == MpGoodsCategory.UREA
        || d.startsWith("3102") || d.startsWith("28342100")) {
      return "supplementary unit (Reg. (EEC) No 2658/87)";
    }
    if (List.of("25231000", "25232100", "25232900", "25239000").contains(d)) {
      return "t clinker";
    }
    return "t";
  }

  /** True for 7205, which Table 1 lists under two categories (p. 15 and p. 16). */
  public static boolean isAmbiguous(String cn) {
    return digits(cn).startsWith("7205");
  }

  /**
   * True when only direct emissions count (Reg. 2023/956 Annex II). False means indirect
   * emissions of electricity consumption are part of the embedded emissions.
   */
  public static boolean directOnly(String cn) {
    String d = digits(cn);
    if (d.isEmpty()) {
      return false;
    }
    for (String ex : ANNEX_II_72_EXCEPTIONS) {
      if (d.startsWith(ex)) {
        return false;
      }
    }
    for (String p : ANNEX_II_DIRECT_ONLY) {
      if (d.startsWith(p)) {
        return true;
      }
    }
    return false;
  }
}
