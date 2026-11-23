package com.cbam.backend.monitoringplan.model;

import com.fasterxml.jackson.databind.JsonNode;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

/** Plain value types of the monitoring plan engine (no persistence). */
public final class MpRecords {

  private MpRecords() {
  }

  /**
   * Where a value comes from. {@code type} e.g. COMPANY, INSTALLATION, CALCULATION_ANSWER,
   * CALCULATION_RESULT, PLAN_VERSION, RULE; {@code id} the record id; {@code code} the column or
   * question code; {@code label} a human-readable hint shown next to the value.
   */
  public record SourceRef(String type, Long id, String code, String label) {
  }

  /** One competing value of a conflicting field. */
  public record ConflictValue(JsonNode value, List<SourceRef> sources) {
  }

  /** A plan field as produced by prefill or edited by the user. */
  public record Field(String key, MpElement element, JsonNode value, MpOrigin origin,
      List<SourceRef> sources, boolean confirmed, boolean conflict,
      List<ConflictValue> conflicts) {

    public boolean hasValue() {
      return value != null && !value.isNull()
          && !(value.isTextual() && value.asText().isBlank())
          && !(value.isContainerNode() && value.isEmpty());
    }
  }

  /** Kind of process link (element 13 diagram, elements 14, 16, 17, 20, 21). */
  public enum FlowType {
    INTERNAL_PRECURSOR, PURCHASED_PRECURSOR, GOODS_DELIVERED, HEAT_IMPORT, HEAT_EXPORT,
    WASTE_GAS_IMPORT, WASTE_GAS_EXPORT, ELECTRICITY_IMPORT, ELECTRICITY_EXPORT, CO2_TRANSFER
  }

  /** A link between two nodes (process ids, "SUPPLIER:<name>|<country>", "OUT:DELIVERED"...). */
  public record Link(String key, String from, String to, FlowType type, String material,
      String cnCode, MpOrigin origin, List<SourceRef> sources, boolean confirmed) {
  }

  /**
   * One calculation of the same company as read-only prefill input.
   * {@code answers}: question code to answer texts in answer order (JSON rows for repeatable questions).
   * {@code installationRef}: id from IS_/CE_/AL2_INSTALLATION_REF, or null.
   * {@code explicitlyLinked}: a documented monitoring_plan_calc_link row exists.
   * {@code completed}: the wizard was finished (status COMPLETED), so an empty repeatable answer
   * means "nothing entered" and may be suggested as "none".
   */
  public record CalcSource(Long calculationId, Long companyId, String productCategory,
      Long installationRef, boolean explicitlyLinked, boolean completed,
      Map<String, List<AnswerText>> answers, OffsetDateTime modifiedAt) {
  }

  /** Answer text with the id of the calculation_answer row (for the source reference). */
  public record AnswerText(Long answerId, String text) {
  }

  /** Company / installation facts as read-only prefill input. */
  public record Site(Long companyId, String companyName, String companyCountry,
      String registrationNumber, String contactPerson, Long installationId,
      Long installationCompanyId, String installationName, String address, String country,
      String unLocode, String latitude, String longitude, String registryId) {
  }

  /** Everything the prefill engine may read. */
  public record SourceData(Site site, List<CalcSource> calculations,
      Map<String, Field> previousConfirmedFields, Integer previousVersionNo, Long previousPlanId) {
  }

  /** Result of the prefill engine. */
  public record PrefillResult(Map<String, Field> fields, List<Link> links,
      List<Long> usedCalculationIds, List<SkippedCalculation> skipped) {
  }

  /** A calculation of the company that was not used, and why. */
  public record SkippedCalculation(Long calculationId, String reason) {
  }
}
