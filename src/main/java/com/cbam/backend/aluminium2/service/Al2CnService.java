package com.cbam.backend.aluminium2.service;

import com.cbam.backend.aluminium2.model.Al2Category;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Service;

/**
 * CN scope of Aluminium II (docs/aluminium2-implementation-spec.md §2.1). A constant positive
 * list; nothing in cn_codes is read or written (the 14 aluminium rows there belong to the old
 * Aluminium category).
 */
@Service
public class Al2CnService {

  /** Error codes of spec §7. */
  public static final String E_FORMAT = "AL2_E_CN_FORMAT";
  /** See {@link #E_FORMAT}. */
  public static final String E_EXCLUDED = "AL2_E_CN_EXCLUDED";
  /** See {@link #E_FORMAT}. */
  public static final String E_NOT_CBAM = "AL2_E_CN_NOT_CBAM_ALUMINIUM";

  /**
   * Headings excluded from CBAM: 7602 aluminium waste and scrap, 7615 household articles
   * (not in CBAM-R Annex I p. 47-48; Guidance 05e Table 2-1 fn 5, p. 11).
   */
  public static final List<String> EXCLUDED = List.of("7602", "7615");

  /** One heading of the positive list. */
  public record Heading(String heading, String digits, Al2Category category, String description) {
  }

  /** One 8-digit suggestion (display only, OQ-AL2-10). */
  public record Suggestion(String cnCode, String cnDigits, String description) {
  }

  /**
   * Result of a CN validation.
   *
   * @param errorCode null when valid
   */
  public record CnValidation(String errorCode, String cnDigits, Heading heading,
      boolean inSuggestionList) {
    /** True when the code is in scope. */
    public boolean ok() {
      return errorCode == null;
    }

    /** Category of the heading (null on error). */
    public Al2Category category() {
      return heading == null ? null : heading.category();
    }
  }

  /**
   * The 14 headings of CBAM-R Annex I (consolidated, p. 47-48) with the aggregated goods category of
   * Implementing Regulation (EU) 2025/2547 Annex I pt 2 Table 1 (p. 17-18); descriptions as printed
   * in docs/aluminium2-implementation-spec.md §1.1 (Guidance 05e Table 2-1, p. 9-10). 4/6-digit
   * codes include all 8-digit codes with the same initial digits (G05e Table 2-1 fn 3, p. 9).
   */
  public static final List<Heading> HEADINGS = List.of(
      h("7601", Al2Category.UNWROUGHT_ALUMINIUM, "Unwrought aluminium"),
      h("7603", Al2Category.ALUMINIUM_PRODUCTS, "Aluminium powders and flakes"),
      h("7604", Al2Category.ALUMINIUM_PRODUCTS, "Aluminium bars, rods and profiles"),
      h("7605", Al2Category.ALUMINIUM_PRODUCTS, "Aluminium wire"),
      h("7606", Al2Category.ALUMINIUM_PRODUCTS,
          "Aluminium plates, sheets and strip, of a thickness exceeding 0,2 mm"),
      h("7607", Al2Category.ALUMINIUM_PRODUCTS,
          "Aluminium foil (…) of a thickness (excluding any backing) not exceeding 0,2 mm"),
      h("7608", Al2Category.ALUMINIUM_PRODUCTS, "Aluminium tubes and pipes"),
      h("7609 00 00", Al2Category.ALUMINIUM_PRODUCTS,
          "Aluminium tube or pipe fittings (for example, couplings, elbows, sleeves)"),
      h("7610", Al2Category.ALUMINIUM_PRODUCTS, "Aluminium structures (…)"),
      h("7611 00 00", Al2Category.ALUMINIUM_PRODUCTS,
          "Aluminium reservoirs, tanks, vats and similar containers (…) exceeding 300 litres (…)"),
      h("7612", Al2Category.ALUMINIUM_PRODUCTS,
          "Aluminium casks, drums, cans, boxes and similar containers (…) not exceeding 300 litres"
              + " (…)"),
      h("7613 00 00", Al2Category.ALUMINIUM_PRODUCTS,
          "Aluminium containers for compressed or liquefied gas"),
      h("7614", Al2Category.ALUMINIUM_PRODUCTS,
          "Stranded wire, cables, plaited bands and the like, of aluminium, not electrically "
              + "insulated"),
      h("7616", Al2Category.ALUMINIUM_PRODUCTS, "Other articles of aluminium"));

  /**
   * The 58 eight-digit aluminium codes of the communication template
   * "6 CBAM SEE V2.1_Example Aluminium_final.xlsx", sheet Parameters_CNCodes, rows 514-571
   * (columns B and C, English as printed). Suggestions only: any 8-digit code under a heading is
   * accepted (spec §2.1, OQ-AL2-10; the CN nomenclature is not in docs/cbam-sources).
   */
  public static final List<Suggestion> SUGGESTIONS = List.of(
      s("7601 10 10", "Aluminium slabs, not alloyed, unwrought"),
      s("7601 10 90", "Aluminium, not alloyed, unwrought (excl. slabs)"),
      s("7601 20 30", "Unwrought aluminium alloys in the form of slabs"),
      s("7601 20 40", "Unwrought aluminium alloys in the form of billets"),
      s("7601 20 80", "Unwrought aluminium alloys (excl. slabs and billets)"),
      s("7603 10 00", "Powders of aluminium, of non-lamellar structure (excl. pellets of aluminium)"),
      s("7603 20 00", "Powders of aluminium, of lamellar structure, and flakes of aluminium (excl. pellets of aluminium, and spangles)"),
      s("7604 10 10", "Bars, rods and profiles, of non-alloy aluminium"),
      s("7604 10 90", "Profiles of non-alloy aluminium, n.e.s."),
      s("7604 21 00", "Hollow profiles of aluminium alloys, n.e.s."),
      s("7604 29 10", "Bars and rods of aluminium alloys"),
      s("7604 29 90", "Solid profiles, of aluminium alloys, n.e.s."),
      s("7605 11 00", "Wire of non-alloy aluminium, with a maximum cross-sectional dimension of > 7 mm (excl. stranded wire, cables, plaited bands and the like and other articles of heading 7614, and electrically insulated wires)"),
      s("7605 19 00", "Wire of non-alloy aluminium, with a maximum cross-sectional dimension of <= 7 mm (other than stranded wires, cables, ropes and other articles of heading 7614, electrically insulated wires, strings for musical instruments)"),
      s("7605 21 00", "Wire of aluminium alloys, with a maximum cross-sectional dimension of > 7 mm (excl. stranded wire, cables, plaited bands and the like and other articles of heading 7614, and electrically insulated wires)"),
      s("7605 29 00", "Wire, of aluminium alloys, having a maximum cross-sectional dimension of <= 7 mm (other than stranded wires, cables, ropes and other articles of heading 7614, electrically insulated wires, strings for musical instruments)"),
      s("7606 11 30", "Aluminium Composite Panel, of non-alloy aluminium, of a thickness of > 0,2 mm"),
      s("7606 11 50", "Plates, sheets and strip, of non-alloy aluminium, of a thickness of > 0,2 mm, square or rectangular, painted, varnished or coated with plastics (excl. Aluminium Composite Panel)"),
      s("7606 11 91", "Plates, sheets and strip, of non-alloy aluminium, of a thickness of > 0,2 mm but < 3 mm, square or rectangular (excl. such products painted, varnished or coated with plastics, and expanded plates, sheets and strip)"),
      s("7606 11 93", "Plates, sheets and strip, of non-alloy aluminium, of a thickness of >= 3 mm but < 6 mm, square or rectangular (excl. such products painted, varnished or coated with plastics)"),
      s("7606 11 99", "Plates, sheets and strip, of non-alloy aluminium, of a thickness of >= 6 mm, square or rectangular (excl. such products painted, varnished or coated with plastics)"),
      s("7606 12 11", "Beverage can body stock, of aluminium alloys, of a thickness of > 0,2 mm"),
      s("7606 12 19", "Beverage can end stock and tab stock, of aluminium alloys, of a thickness of > 0,2 mm"),
      s("7606 12 30", "Aluminium Composite Panel, of aluminium alloys, of a thickness of > 0,2 mm"),
      s("7606 12 50", "Plates, sheets and strip, of aluminium alloys, of a thickness of > 0,2 mm, square or rectangular, painted, varnished or coated with plastics (excl. beverage can body stock, end stock and tab stock, and Aluminium Composite Panel)"),
      s("7606 12 92", "Plates, sheets and strip, of aluminium alloys, of a thickness of > 0,2 mm but < 3 mm, square or rectangular (excl. painted, varnished or coated with plastics, expanded plates, sheets and strip, beverage can body stock, end stock and tab stock)"),
      s("7606 12 93", "Plates, sheets and strip, of aluminium alloys, of a thickness of >= 3 mm but < 6 mm, square or rectangular (excl. such products painted, varnished or coated with plastics)"),
      s("7606 12 99", "Plates, sheets and strip, of aluminium alloys, of a thickness of >= 6 mm, square or rectangular (excl. such products painted, varnished or coated with plastics)"),
      s("7606 91 00", "Plates, sheets and strip, of non-alloy aluminium, of a thickness of > 0,2 mm (other than square or rectangular)"),
      s("7606 92 00", "Plates, sheets and strip, of aluminium alloys, of a thickness of > 0,2 mm (other than square or rectangular)"),
      s("7607 11 11", "Aluminium foil, not backed, rolled but not further worked, of a thickness of < 0,021 mm, in rolls of a weight of <= 10 kg (excl. stamping foils of heading 3212, and foil made up as christmas tree decorating material)"),
      s("7607 11 19", "Aluminium foil, not backed, rolled but not further worked, of a thickness of < 0,021 mm (excl. stamping foils of heading 3212, and foil made up as christmas tree decorating material and in rolls of a weight <= 10 kg)"),
      s("7607 11 90", "Aluminium foil, not backed, rolled but not further worked, of a thickness of >= 0,021 mm but <= 2 mm (excl. stamping foils of heading 3212, and foil made up as christmas tree decorating material)"),
      s("7607 19 10", "Aluminium foil, not backed, rolled and further worked, of a thickness of < 0,021 mm (excl. stamping foils of heading 3212, and foil made up as christmas tree decorating material)"),
      s("7607 19 90", "Aluminium foil, not backed, rolled and further worked, of a thickness (excl. any backing) from 0,021 mm to 0,2 mm (excl. stamping foils of heading 3212, and foil made up as christmas tree decorating material)"),
      s("7607 20 10", "Aluminium foil, backed, of a thickness (excl. any backing) of < 0,021 mm (excl. stamping foils of heading 3212, and foil made up as christmas tree decorating material)"),
      s("7607 20 91", "Aluminium Composite Panel, of a thickness <= 0,2 mm"),
      s("7607 20 99", "Aluminium foil, backed, of a thickness (excl. any backing) of >= 0,021 mm but <= 0,2 mm (excl. stamping foils of heading 3212, foil made up as christmas tree decorating material, and Aluminium Composite Panel)"),
      s("7608 10 00", "Tubes and pipes of non-alloy aluminium (excl. hollow profiles)"),
      s("7608 20 20", "Tubes and pipes of aluminium alloys, welded (excl. hollow profiles)"),
      s("7608 20 81", "Tubes and pipes of aluminium alloys, not further worked than extruded (excl. hollow profiles)"),
      s("7608 20 89", "Tubes and pipes of aluminium alloys (excl. such products welded or not further worked than extruded, and hollow profiles)"),
      s("7609 00 00", "Aluminium tube or pipe fittings \"e.g., couplings, elbows, sleeves\""),
      s("7610 10 00", "Doors, windows and their frames and thresholds for door, of aluminium (excl. door furniture)"),
      s("7610 90 10", "Bridges and bridge-sections, towers and lattice masts, of aluminium"),
      s("7610 90 90", "Structures and parts of structures, of aluminium, n.e.s., and plates, rods, profiles, tubes and the like, prepared for use in structures, of aluminium, n.e.s. (excl. prefabricated buildings of heading 9406, doors and windows and their frames and thresholds for doors, bridges and bridge-sections, towers and lattice masts)"),
      s("7611 00 00", "Reservoirs, tanks, vats and similar containers, of aluminium, for any material (other than compressed or liquefied gas), of a capacity of > 300 l, not fitted with mechanical or thermal equipment, whether or not lined or heat-insulated (excl. containers specifically constructed or equipped for one or more types of transport)"),
      s("7612 10 00", "Collapsible tubular containers, of aluminium"),
      s("7612 90 20", "Containers of a kind used for aerosols, of aluminium"),
      s("7612 90 30", "Casks, drums, cans, boxes and similar containers, of aluminium, manufactured from foil of a thickness <= 0,2 mm"),
      s("7612 90 80", "Casks, drums, cans, boxes and similar containers <= 300 l, of aluminium, for any material (other than compressed or liquefied gas), n.e.s. (other than collapsible tubular containers, containers for aerosols and containers manufactured from foil of a thickness <= 0,2 mm"),
      s("7613 00 00", "Aluminium containers for compressed or liquefied gas"),
      s("7614 10 00", "Stranded wire, cables, plaited bands and the like, of aluminium, with steel core (excl. such products electrically insulated)"),
      s("7614 90 00", "Stranded wires, cables, ropes and similar articles, of aluminium (other than with steel core and electrically insulated products)"),
      s("7616 10 00", "Nails, tacks, staples, screws, bolts, nuts, screw hooks, rivets, cotters, cotter pins, washers and similar articles, of aluminium (excl. staples in strips, plugs, bungs and the like, threaded)"),
      s("7616 91 00", "Cloth, grill, netting and fencing, of aluminium wire (excl. cloth of metal fibres for clothing, lining and similar uses, and cloth, grill and netting made into hand sieves or machine parts)"),
      s("7616 99 10", "Articles of aluminium, cast, n.e.s."),
      s("7616 99 90", "Articles of aluminium, uncast, n.e.s."));

  private static Heading h(String code, Al2Category c, String description) {
    return new Heading(code, digits(code), c, description);
  }

  private static Suggestion s(String code, String description) {
    return new Suggestion(code, digits(code), description);
  }

  /** Digits only ("7606 11 99" to "76061199"); null-safe (null to ""). */
  public static String digits(String code) {
    return code == null ? "" : code.replaceAll("[\\s.]", "");
  }

  /** "76061199" to "7606 11 99" (8 digits), otherwise unchanged. */
  public static String format(String digits) {
    if (digits == null || digits.length() != 8) {
      return digits;
    }
    return digits.substring(0, 4) + " " + digits.substring(4, 6) + " " + digits.substring(6);
  }

  /**
   * Validates a declared good, process output or precursor code: exactly 8 digits (app rule, spec
   * §2.1), not excluded, under one of the 14 headings.
   */
  public CnValidation validate(String cn) {
    return check(cn);
  }

  /** Static form of {@link #validate(String)}. */
  public static CnValidation check(String cn) {
    String d = digits(cn);
    if (!d.matches("\\d{8}")) {
      return new CnValidation(E_FORMAT, d, null, false);
    }
    if (EXCLUDED.contains(d.substring(0, 4))) {
      return new CnValidation(E_EXCLUDED, d, null, false);
    }
    Optional<Heading> h = HEADINGS.stream().filter(x -> d.startsWith(x.digits())).findFirst();
    if (h.isEmpty()) {
      return new CnValidation(E_NOT_CBAM, d, null, false);
    }
    boolean inList = SUGGESTIONS.stream().anyMatch(s -> s.cnDigits().equals(d));
    return new CnValidation(null, d, h.get(), inList);
  }

  /** Headings with their suggestions, in the order of spec §1.1. */
  public Map<Heading, List<Suggestion>> mapping() {
    Map<Heading, List<Suggestion>> m = new LinkedHashMap<>();
    for (Heading h : HEADINGS) {
      List<Suggestion> list = new ArrayList<>();
      for (Suggestion s : SUGGESTIONS) {
        if (s.cnDigits().startsWith(h.digits())) {
          list.add(s);
        }
      }
      m.put(h, list);
    }
    return m;
  }
}
