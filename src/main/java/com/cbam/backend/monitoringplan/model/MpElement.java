package com.cbam.backend.monitoringplan.model;

/**
 * The 22 minimum elements of a monitoring plan, Implementing Regulation (EU) 2025/2547, Annex II,
 * point A.5 "Monitoring plan" (docs/cbam-sources/OJ-L-202502547.pdf, pp. 31-33). English titles are
 * short forms of the printed text; the plan document cites the full element number.
 * The UI group follows the user brief, section 5 (user flow).
 */
public enum MpElement {
  E01(1, MpGroup.REVIEW, "Date and version number of the monitoring plan"),
  E02(2, MpGroup.INSTALLATION_PRODUCTS, "Description of the installation and production processes"),
  E03(3, MpGroup.INSTALLATION_PRODUCTS,
      "Goods produced by CN code and functional unit (clinker / nitrogen content, precursors not covered by separate processes)"),
  E04(4, MpGroup.PROCESSES_BOUNDARIES, "CBAM production processes and routes, goods delivered per process"),
  E05(5, MpGroup.PROCESSES_BOUNDARIES, "Non-CBAM goods produced per production process and quantity"),
  E06(6, MpGroup.INSTALLATION_PRODUCTS, "Relevant CBAM benchmarks for the free allocation adjustment"),
  E07(7, MpGroup.SOURCES_METHODS, "Methods for monitoring data per production process (calculation / measurement systems)"),
  E08(8, MpGroup.SOURCES_METHODS, "Methods for determining calculation factors and sampling plan"),
  E09(9, MpGroup.SOURCES_METHODS, "Source streams and emission sources per production process"),
  E10(10, MpGroup.SOURCES_METHODS, "Source streams under the standard method or the mass balance method (B.3.4)"),
  E11(11, MpGroup.SOURCES_METHODS, "Emission sources under a measurement-based methodology (B.6)"),
  E12(12, MpGroup.SOURCES_METHODS, "Monitoring methodology for PFCs from primary aluminium production"),
  E13(13, MpGroup.PROCESSES_BOUNDARIES,
      "Diagram and process description with system boundaries (no double counting, no data gaps)"),
  E14(14, MpGroup.MATERIALS_PRECURSORS, "Precursors per production process; supplier name and country if produced elsewhere"),
  E15(15, MpGroup.MATERIALS_PRECURSORS, "Zero-rated fuels and how their zero-rating is demonstrated"),
  E16(16, MpGroup.MATERIALS_PRECURSORS, "Measurable heat imported / exported, partner installations and methods"),
  E17(17, MpGroup.SOURCES_METHODS, "Electricity produced inside the installation (co-generation, separate, fossil/renewable, exported)"),
  E18(18, MpGroup.SOURCES_METHODS, "Evidence for indirect emissions based on actual emissions (D.4.3)"),
  E19(19, MpGroup.SOURCES_METHODS, "Evidence for embedded emissions of electricity imported into the EU based on actual emissions (D.2.4)"),
  E20(20, MpGroup.MATERIALS_PRECURSORS, "Waste gases produced, used, imported or exported, partner installations"),
  E21(21, MpGroup.MATERIALS_PRECURSORS, "CO2 capture, storage and/or use (B.8.2, B.8.3)"),
  E22(22, MpGroup.CONTROLS, "Control system for data quality (a)-(h)");

  private final int number;
  private final MpGroup group;
  private final String englishTitle;

  MpElement(int number, MpGroup group, String englishTitle) {
    this.number = number;
    this.group = group;
    this.englishTitle = englishTitle;
  }

  public int number() {
    return number;
  }

  public MpGroup group() {
    return group;
  }

  public String englishTitle() {
    return englishTitle;
  }

  /** Source citation of the element. */
  public String source() {
    return "Implementing Regulation (EU) 2025/2547, Annex II, point A.5, element " + number;
  }

  public static MpElement of(int number) {
    for (MpElement e : values()) {
      if (e.number == number) {
        return e;
      }
    }
    throw new IllegalArgumentException("No A.5 element " + number);
  }
}
