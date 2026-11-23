package com.cbam.backend.monitoringplan;

import static com.cbam.backend.monitoringplan.MpFixtures.COMPANY;
import static com.cbam.backend.monitoringplan.MpFixtures.M;
import static com.cbam.backend.monitoringplan.MpFixtures.OTHER_COMPANY;
import static com.cbam.backend.monitoringplan.MpFixtures.SITE_A;
import static com.cbam.backend.monitoringplan.MpFixtures.SITE_B;
import static com.cbam.backend.monitoringplan.MpFixtures.json;
import static com.cbam.backend.monitoringplan.MpFixtures.prefill;
import static com.cbam.backend.monitoringplan.MpFixtures.questions;
import static com.cbam.backend.monitoringplan.MpFixtures.status;
import static com.cbam.backend.monitoringplan.MpFixtures.user;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.cbam.backend.monitoringplan.MpFixtures.Calc;
import com.cbam.backend.monitoringplan.model.MpElement;
import com.cbam.backend.monitoringplan.model.MpFieldKey;
import com.cbam.backend.monitoringplan.model.MpGoodsCategory;
import com.cbam.backend.monitoringplan.model.MpGroup;
import com.cbam.backend.monitoringplan.model.MpOrigin;
import com.cbam.backend.monitoringplan.model.MpRecords.CalcSource;
import com.cbam.backend.monitoringplan.model.MpRecords.Field;
import com.cbam.backend.monitoringplan.model.MpRecords.FlowType;
import com.cbam.backend.monitoringplan.model.MpRecords.Link;
import com.cbam.backend.monitoringplan.model.MpRecords.PrefillResult;
import com.cbam.backend.monitoringplan.model.MpRecords.SourceData;
import com.cbam.backend.monitoringplan.service.MpApplicabilityEngine;
import com.cbam.backend.monitoringplan.service.MpApplicabilityEngine.QuestionState;
import com.cbam.backend.monitoringplan.service.MpApplicabilityEngine.Status;
import com.cbam.backend.monitoringplan.service.MpBoundaryChecker;
import com.cbam.backend.monitoringplan.service.MpBoundaryChecker.Issue;
import com.cbam.backend.monitoringplan.service.MpBoundaryChecker.Severity;
import com.cbam.backend.monitoringplan.service.MpCnClassifier;
import com.cbam.backend.monitoringplan.service.MpDiagramBuilder;
import com.cbam.backend.monitoringplan.service.MpLinkDeriver;
import com.cbam.backend.monitoringplan.service.MpPlanLogic;
import com.cbam.backend.monitoringplan.service.MpPlanLogic.Patch;
import com.cbam.backend.monitoringplan.service.MpPrefillEngine;
import com.fasterxml.jackson.databind.JsonNode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Acceptance cases of the user brief (section 7) for the monitoring plan module, phase 1. */
class MonitoringPlanAcceptanceTest {

  // ------------------------------------------------------------------ fixtures per sector

  /** Cement: own kiln + cement mill (cf. communication-templates/1 "Clinker and cement"). */
  static Calc cementOwnClinker(long id, Long site) {
    return new Calc(id, COMPANY, "Cement").site(site)
        .add("CBAM_PRODUCT_ENTRY", "{\"product_name\":\"Portland cement CEM I\",\"cn_code\":\"2523 29 00\","
            + "\"quantity\":\"100\",\"country_of_origin\":\"Bosnia and Herzegovina\",\"klinker_udio_posto\":\"95\"}")
        .add("CE_PROCESS_ENTRY", "{\"process_id\":\"P1\",\"naziv\":\"Peć za klinker\",\"tip\":\"SINGLE\","
            + "\"kategorija\":\"CEMENT_CLINKER\",\"obuhvacene_kategorije\":[],\"proizvodi\":[{\"cn_code\":\"2523 10 00\",\"kolicina\":\"1255000\"}]}")
        .add("CE_PROCESS_ENTRY", "{\"process_id\":\"P2\",\"naziv\":\"Cementni mlin\",\"tip\":\"SINGLE\","
            + "\"kategorija\":\"CEMENT\",\"obuhvacene_kategorije\":[],\"proizvodi\":[{\"cn_code\":\"2523 29 00\",\"kolicina\":\"1321052\",\"klinker_udio_posto\":\"95\"}]}")
        .add("CE_FUEL_ENTRY", "{\"process_id\":\"P1\",\"gorivo\":\"OTHER_BITUMINOUS_COAL\",\"naziv_ostalo\":\"\","
            + "\"jedinica\":\"t\",\"kolicina\":\"88000\",\"bf_posto\":\"0\",\"izvor_faktora\":\"STANDARD_TABLE\",\"primjena\":\"KILN\"}")
        .add("CE_PROCESS_MATERIAL_ENTRY", "{\"process_id\":\"P1\",\"vrsta\":\"KILN_CARBONATE\",\"materijal\":\"CaCO3\","
            + "\"metoda_karbonata\":\"A\",\"kolicina\":\"1500000\"}")
        .add("CE_ELECTRICITY_ENTRY", "{\"process_id\":\"P2\",\"mwh\":\"60000\",\"izvor\":\"GRID\","
            + "\"drzava\":\"Bosnia and Herzegovina\",\"ef\":\"\",\"dokazi\":false}")
        .add("CE_PRECURSOR_ENTRY", "{\"process_id\":\"P2\",\"kategorija\":\"CEMENT_CLINKER\",\"cn_code\":\"2523 10 00\","
            + "\"izvor\":\"INTERNAL_PROCESS\",\"izvorni_process_id\":\"P1\",\"kolicina\":\"1255000\"}");
  }

  /** Cement: grinding of purchased clinker only. */
  static Calc cementGrindingOnly(long id, Long site) {
    return new Calc(id, COMPANY, "Cement").site(site)
        .add("CBAM_PRODUCT_ENTRY", "{\"product_name\":\"CEM II\",\"cn_code\":\"2523 29 00\",\"quantity\":\"50\","
            + "\"klinker_udio_posto\":\"80\"}")
        .add("CE_PROCESS_ENTRY", "{\"process_id\":\"P1\",\"naziv\":\"Cementni mlin\",\"tip\":\"SINGLE\","
            + "\"kategorija\":\"CEMENT\",\"proizvodi\":[{\"cn_code\":\"2523 29 00\",\"kolicina\":\"500000\",\"klinker_udio_posto\":\"80\"}]}")
        .add("CE_ELECTRICITY_ENTRY", "{\"process_id\":\"P1\",\"mwh\":\"20000\",\"izvor\":\"GRID\",\"drzava\":\"Serbia\"}")
        .add("CE_PRECURSOR_ENTRY", "{\"process_id\":\"P1\",\"kategorija\":\"CEMENT_CLINKER\",\"cn_code\":\"2523 10 00\","
            + "\"izvor\":\"PURCHASED\",\"kolicina\":\"400000\",\"drzava\":\"Serbia\",\"postrojenje\":\"Clinker Works Beočin\",\"podaci\":\"DEFAULT\"}");
  }

  /** Iron and steel: EAF crude steel + rolling mill (cf. communication-templates/3). */
  static Calc steelEaf(long id, Long site) {
    return new Calc(id, COMPANY, "Iron and Steel").site(site)
        .add("CBAM_PRODUCT_ENTRY", "{\"product_name\":\"Toplovaljani lim\",\"cn_code\":\"7208 51 20\",\"quantity\":\"100\"}")
        .add("IS_PROCESS_ENTRY", "{\"process_id\":\"P1\",\"naziv\":\"Čeličana EAF\",\"tip\":\"SINGLE\",\"kategorija\":\"CRUDE_STEEL\","
            + "\"ruta\":[\"EAF\"],\"metoda\":\"MASS_BALANCE\",\"proizvodi\":[{\"cn_code\":\"7207 11 14\",\"kolicina\":\"2234000\"}]}")
        .add("IS_PROCESS_ENTRY", "{\"process_id\":\"P2\",\"naziv\":\"Valjaonica\",\"tip\":\"SINGLE\",\"kategorija\":\"IRON_STEEL_PRODUCTS\","
            + "\"ruta\":[\"FORMING\"],\"metoda\":\"STANDARD\",\"proizvodi\":[{\"cn_code\":\"7208 51 20\",\"kolicina\":\"2000000\"}]}")
        .add("IS_MASS_BALANCE_ENTRY", "{\"process_id\":\"P1\",\"smjer\":\"INPUT\",\"materijal\":\"STEEL_SCRAP\",\"naziv\":\"Čelični otpad\"}")
        .add("IS_FUEL_ENTRY", "{\"process_id\":\"P2\",\"gorivo\":\"NATURAL_GAS\",\"bf_posto\":\"0\",\"izvor_faktora\":\"STANDARD_TABLE\"}")
        .add("IS_WASTE_GAS_ENTRY", "{\"process_id\":\"P1\",\"smjer\":\"EXPORT\",\"plin\":\"CONVERTER_GAS\",\"kolicina\":\"100\"}")
        .add("IS_PRECURSOR_ENTRY", "{\"process_id\":\"P2\",\"cn_code\":\"7207 11 14\",\"kategorija\":\"CRUDE_STEEL\","
            + "\"izvor\":\"INTERNAL_PROCESS\",\"izvorni_process_id\":\"P1\",\"kolicina\":\"2100000\"}");
  }

  /** Iron and steel: sinter plant (CN 2601 12 00) with grid electricity. */
  static Calc sinter(long id, Long site) {
    return new Calc(id, COMPANY, "Iron and Steel").site(site)
        .add("CBAM_PRODUCT_ENTRY", "{\"product_name\":\"Sinter\",\"cn_code\":\"2601 12 00\",\"quantity\":\"1000\"}")
        .add("IS_PROCESS_ENTRY", "{\"process_id\":\"P1\",\"naziv\":\"Sinter postrojenje\",\"tip\":\"SINGLE\",\"kategorija\":\"SINTERED_ORE\","
            + "\"ruta\":[\"SINTERING\"],\"metoda\":\"STANDARD\",\"proizvodi\":[{\"cn_code\":\"2601 12 00\",\"kolicina\":\"1000\"}]}")
        .add("IS_ELECTRICITY_ENTRY", "{\"process_id\":\"P1\",\"mwh\":\"5000\",\"izvor\":\"GRID\",\"drzava\":\"Bosnia and Herzegovina\"}");
  }

  /** Aluminium II: primary smelter with PFC entry. */
  static Calc aluminiumPrimary(long id, Long site) {
    return new Calc(id, COMPANY, "Aluminium II").site(site)
        .add("CBAM_PRODUCT_ENTRY", "{\"product_name\":\"Ingot\",\"cn_code\":\"7601 10 10\",\"quantity\":\"10\"}")
        .add("AL2_PROCESS_ENTRY", "{\"process_id\":\"P1\",\"naziv\":\"Elektroliza i livnica\",\"tip\":\"SINGLE\","
            + "\"kategorija\":\"UNWROUGHT_ALUMINIUM\",\"rute\":[\"PRIMARY_SMELTING\"],\"proizvodi\":[{\"cn_code\":\"7601 10 10\",\"kolicina\":\"120000\"}]}")
        .add("AL2_ANODE_ENTRY", "{\"process_id\":\"P1\",\"vrsta\":\"PREBAKED_ANODE\",\"naziv\":\"Kupljene anode\"}")
        .add("AL2_PFC_ENTRY", "{\"process_id\":\"P1\",\"metoda\":\"SLOPE\",\"tehnologija\":\"CWPB\",\"izvor_faktora\":\"INSTALLATION_SPECIFIC\"}");
  }

  /** Aluminium II: fence maker (7610, downstream) with purchased profiles from a supplier. */
  static Calc fenceMaker(long id, Long site) {
    return new Calc(id, COMPANY, "Aluminium II").site(site)
        .add("CBAM_PRODUCT_ENTRY", "{\"product_name\":\"Aluminijska ograda\",\"cn_code\":\"7610 90 90\",\"quantity\":\"40\"}")
        .add("AL2_PROCESS_ENTRY", "{\"process_id\":\"P1\",\"naziv\":\"Izrada ograda\",\"tip\":\"SINGLE\","
            + "\"kategorija\":\"ALUMINIUM_PRODUCTS\",\"rute\":[],\"proizvodi\":[{\"cn_code\":\"7610 90 90\",\"kolicina\":\"400\"}]}")
        .add("AL2_FUEL_ENTRY", "{\"process_id\":\"P1\",\"gorivo\":\"NATURAL_GAS\",\"bf_posto\":\"0\",\"izvor_faktora\":\"STANDARD_TABLE\"}")
        .add("AL2_PRECURSOR_ENTRY", "{\"process_id\":\"P1\",\"cn_code\":\"7604 21 00\",\"izvor\":\"PURCHASED\",\"kolicina\":\"420\","
            + "\"drzava\":\"Türkiye\",\"postrojenje\":\"Profil Alüminyum A.Ş.\",\"podaci\":\"DEFAULT\",\"ruta_prekursora\":\"UNKNOWN\"}");
  }

  // ------------------------------------------------------------------ one case per sector

  @Nested
  class Cement {
    @Test
    void ownClinker_kilnQuestionsOpen_andValuesComeFromTheCalculator() {
      Map<String, Field> f = prefill(SITE_A, cementOwnClinker(1, SITE_A));
      assertThat(f.get(MpFieldKey.GOODS.key()).origin()).isEqualTo(MpOrigin.APP);
      assertThat(f.get(MpFieldKey.CEMENT_CLINKER_SOURCE.key()).value().asText()).isEqualTo("OWN");
      assertThat(f.get(MpFieldKey.CEMENT_CLINKER_SOURCE.key()).origin()).isEqualTo(MpOrigin.SUGGESTION);
      // Art. 4(5): t clinker; A.5 el. 3 clinker content prefilled from klinker_udio_posto.
      assertThat(f.get(MpFieldKey.GOODS_CLINKER_CONTENT.key()).value().get(0).path("clinkerContentPct").asText())
          .isEqualTo("95");
      assertThat(status(f, MpFieldKey.CEMENT_KILN_METHOD)).isEqualTo(Status.ASK);
      // Cement is not in Annex II of Reg. 2023/956 -> indirect emissions questions apply.
      assertThat(status(f, MpFieldKey.ELECTRICITY_CONSUMPTION)).isEqualTo(Status.CONFIRM);
      assertThat(f.get(MpFieldKey.INDIRECT_METHOD.key()).value().asText()).isEqualTo("DEFAULT_GRID");
      assertThat(status(f, MpFieldKey.PFC_METHOD)).isEqualTo(Status.NOT_APPLICABLE);
      assertThat(MpBoundaryChecker.check(f)).noneMatch(i -> i.severity() == Severity.ERROR);
    }

    @Test
    void grindingOfPurchasedClinkerOnly_noKilnQuestions_supplierPrefilled() {
      Map<String, Field> f = prefill(SITE_A, cementGrindingOnly(2, SITE_A));
      assertThat(f.get(MpFieldKey.CEMENT_CLINKER_SOURCE.key()).value().asText()).isEqualTo("PURCHASED");
      assertThat(status(f, MpFieldKey.CEMENT_KILN_METHOD)).isEqualTo(Status.NOT_APPLICABLE);
      JsonNode pre = f.get(MpFieldKey.PRECURSORS.key()).value().get(0);
      assertThat(pre.path("supplierInstallation").asText()).isEqualTo("Clinker Works Beočin");
      assertThat(pre.path("country").asText()).isEqualTo("Serbia");
      assertThat(status(f, MpFieldKey.PRECURSORS)).isEqualTo(Status.CONFIRM);
      assertThat(status(f, MpFieldKey.PRECURSORS_MASS_TRACKING)).isEqualTo(Status.ASK);
      List<Link> links = MpLinkDeriver.derive(f, Set.of());
      assertThat(links).anyMatch(l -> l.type() == FlowType.PURCHASED_PRECURSOR
          && l.from().equals("SUPPLIER:Clinker Works Beočin|Serbia"));
    }
  }

  @Nested
  class IronAndSteel {
    @Test
    void eafRoute_directOnlyGoods_noIndirectQuestions_wasteGasPartnersAsked() {
      Map<String, Field> f = prefill(SITE_A, steelEaf(3, SITE_A));
      assertThat(status(f, MpFieldKey.ELECTRICITY_CONSUMPTION)).isEqualTo(Status.NOT_APPLICABLE);
      assertThat(status(f, MpFieldKey.INDIRECT_ACTUAL_EVIDENCE)).isEqualTo(Status.NOT_APPLICABLE);
      JsonNode methods = f.get(MpFieldKey.SOURCE_STREAM_METHODS.key()).value();
      assertThat(methods.findValuesAsText("method")).contains("MASS_BALANCE", "STANDARD");
      assertThat(status(f, MpFieldKey.WASTE_GASES)).isEqualTo(Status.CONFIRM);
      assertThat(status(f, MpFieldKey.WASTE_GAS_PARTNERS)).isEqualTo(Status.ASK);
      assertThat(MpApplicabilityEngine.profile(f).routes()).extracting(Enum::name)
          .contains("EAF", "FORMING");
    }

    @Test
    void blastFurnaceWithoutRoute_isFlagged() {
      Calc c = new Calc(4, COMPANY, "Iron and Steel").site(SITE_A)
          .add("IS_PROCESS_ENTRY", "{\"process_id\":\"P1\",\"naziv\":\"Visoka peć\",\"kategorija\":\"PIG_IRON\","
              + "\"ruta\":[],\"proizvodi\":[{\"cn_code\":\"7201 10 11\",\"kolicina\":\"10\"}]}");
      assertThat(MpBoundaryChecker.check(prefill(SITE_A, c)))
          .anyMatch(i -> i.code().equals("PROCESS_ROUTE_MISSING"));
    }

    @Test
    void sinteredOre_indirectEmissionsCnCheck() {
      // Reg. 2023/956 Annex II (consolidated p. 49): 2601 12 00 is not listed, CN 72 is.
      assertThat(MpCnClassifier.directOnly("2601 12 00")).isFalse();
      assertThat(MpCnClassifier.directOnly("7208 51 20")).isTrue();
      assertThat(MpCnClassifier.category("2601 12 00")).contains(MpGoodsCategory.SINTERED_ORE);
      Map<String, Field> f = prefill(SITE_A, sinter(5, SITE_A));
      assertThat(MpApplicabilityEngine.profile(f).indirectRelevant()).isTrue();
      assertThat(status(f, MpFieldKey.ELECTRICITY_CONSUMPTION)).isEqualTo(Status.CONFIRM);
      assertThat(status(f, MpFieldKey.ELECTRICITY_OWN_PRODUCTION)).isNotEqualTo(Status.NOT_APPLICABLE);
    }
  }

  @Nested
  class Aluminium {
    @Test
    void primarySmelting_pfcPrefilled() {
      Map<String, Field> f = prefill(SITE_A, aluminiumPrimary(6, SITE_A));
      assertThat(status(f, MpFieldKey.PFC_METHOD)).isEqualTo(Status.CONFIRM);
      assertThat(f.get(MpFieldKey.PFC_METHOD.key()).value().get(0).path("technology").asText())
          .isEqualTo("CWPB");
      // Aluminium is in Annex II of Reg. 2023/956: no indirect emissions questions.
      assertThat(status(f, MpFieldKey.ELECTRICITY_CONSUMPTION)).isEqualTo(Status.NOT_APPLICABLE);
    }

    @Test
    void fenceMaker_existingProductsAndSuppliers_onlyMassTrackingIsAsked() {
      Map<String, Field> f = prefill(SITE_A, fenceMaker(7, SITE_A));
      Map<String, QuestionState> q = questions(f);
      // Products, processes and precursors with supplier come from the app.
      assertThat(q.get(MpFieldKey.GOODS.key()).status()).isEqualTo(Status.CONFIRM);
      assertThat(q.get(MpFieldKey.PROCESSES.key()).status()).isEqualTo(Status.CONFIRM);
      assertThat(q.get(MpFieldKey.PRECURSORS.key()).status()).isEqualTo(Status.CONFIRM);
      JsonNode pre = f.get(MpFieldKey.PRECURSORS.key()).value().get(0);
      assertThat(pre.path("supplierInstallation").asText()).isEqualTo("Profil Alüminyum A.Ş.");
      // Among the goods / process / precursor questions (A.5 el. 3, 4, 14) only the missing
      // mass-tracking question is asked.
      Set<Integer> elements = Set.of(3, 4, 14);
      List<String> asked = q.values().stream()
          .filter(s -> elements.contains(s.element()) && s.status() == Status.ASK)
          .map(QuestionState::key).toList();
      assertThat(asked).containsExactly(MpFieldKey.PRECURSORS_MASS_TRACKING.key());
      assertThat(q.get(MpFieldKey.PFC_METHOD.key()).status()).isEqualTo(Status.NOT_APPLICABLE);
      assertThat(MpBoundaryChecker.check(f)).noneMatch(i -> i.severity() == Severity.ERROR);
    }
  }

  @Nested
  class Fertilisers {
    @Test
    void nitricAcidAndUrea_branchQuestions() {
      // No fertiliser calculator in the app: values entered by the user.
      Map<String, Field> f = new LinkedHashMap<>();
      user(f, MpFieldKey.GOODS, "[{\"cn\":\"2808 00 00\",\"category\":\"NITRIC_ACID\"},"
          + "{\"cn\":\"3102 10 10\",\"category\":\"UREA\"}]");
      assertThat(status(f, MpFieldKey.NITRIC_ACID_N2O_SOURCES)).isEqualTo(Status.ASK);
      assertThat(status(f, MpFieldKey.GOODS_NITROGEN_CONTENT)).isEqualTo(Status.ASK);
      assertThat(status(f, MpFieldKey.UREA_CO2_RECEIVED)).isEqualTo(Status.ASK);
      assertThat(status(f, MpFieldKey.ELECTRICITY_CONSUMPTION)).isEqualTo(Status.ASK);
      assertThat(status(f, MpFieldKey.PFC_METHOD)).isEqualTo(Status.NOT_APPLICABLE);
      assertThat(status(f, MpFieldKey.CEMENT_CLINKER_SOURCE)).isEqualTo(Status.NOT_APPLICABLE);
      // Art. 4(4)(a) 2025/2547: kg N for 2808 00 00.
      assertThat(MpCnClassifier.functionalUnit("2808 00 00")).isEqualTo("kg N");
      assertThat(MpCnClassifier.category("3102 10 10")).contains(MpGoodsCategory.UREA);
      assertThat(MpCnClassifier.category("3102 30 10")).contains(MpGoodsCategory.MIXED_FERTILISERS);
      assertThat(MpCnClassifier.category("3105 60 00")).isEmpty();
    }
  }

  @Nested
  class HydrogenForOwnAmmonia {
    Map<String, Field> plan() {
      Map<String, Field> f = new LinkedHashMap<>();
      // cf. communication-templates/7 "Hydrogen Steam reforming" + ammonia (Haber-Bosch).
      user(f, MpFieldKey.GOODS, "[{\"cn\":\"2804 10 00\",\"category\":\"HYDROGEN\"},"
          + "{\"cn\":\"2814 10 00\",\"category\":\"AMMONIA\"}]");
      user(f, MpFieldKey.PROCESSES, "["
          + "{\"key\":\"P:h2\",\"name\":\"Hydrogen Steam reforming\",\"type\":\"SINGLE\",\"category\":\"HYDROGEN\","
          + "\"routes\":[\"H2_STEAM_REFORMING_POX\"],\"outputs\":[{\"cn\":\"2804 10 00\",\"quantity\":\"30000\"}]},"
          + "{\"key\":\"P:nh3\",\"name\":\"Ammonia synthesis\",\"type\":\"SINGLE\",\"category\":\"AMMONIA\","
          + "\"routes\":[\"NH3_HB_REFORMING\"],\"outputs\":[{\"cn\":\"2814 10 00\",\"quantity\":\"170000\"}]}]");
      user(f, MpFieldKey.HYDROGEN_USE, "\"OWN_AMMONIA\"");
      user(f, MpFieldKey.SOURCE_STREAMS, "[{\"processKey\":\"P:h2\",\"kind\":\"FUEL\",\"name\":\"Natural gas\"}]");
      return f;
    }

    @Test
    void onePlan_internalFlowVisible_noDoubleCounting() {
      Map<String, Field> f = plan();
      user(f, MpFieldKey.PRECURSORS, "[{\"processKey\":\"P:nh3\",\"cn\":\"2804 10 00\",\"category\":\"HYDROGEN\","
          + "\"source\":\"INTERNAL_PROCESS\",\"sourceProcessKey\":\"P:h2\"}]");
      List<Link> links = MpLinkDeriver.derive(f, Set.of());
      assertThat(links).anyMatch(l -> l.type() == FlowType.INTERNAL_PRECURSOR
          && l.from().equals("P:h2") && l.to().equals("P:nh3"));
      // Hydrogen used only for own ammonia is not shown as a delivered good.
      assertThat(links).noneMatch(l -> l.type() == FlowType.GOODS_DELIVERED
          && MpCnClassifier.digits(l.cnCode()).equals("28041000"));
      assertThat(links).anyMatch(l -> l.type() == FlowType.GOODS_DELIVERED
          && MpCnClassifier.digits(l.cnCode()).equals("28141000"));
      assertThat(MpBoundaryChecker.check(f)).noneMatch(i -> i.severity() == Severity.ERROR);
      // Ammonia is not in Annex II of Reg. 2023/956 -> indirect questions apply.
      assertThat(MpApplicabilityEngine.profile(f).indirectRelevant()).isTrue();
      // Diagram from confirmed links only.
      Set<String> confirmed = new HashSet<>();
      links.forEach(l -> confirmed.add(l.key()));
      MpDiagramBuilder.Diagram d = MpDiagramBuilder.build(MpLinkDeriver.derive(f, confirmed));
      assertThat(d.unconfirmedLinks()).isZero();
      assertThat(d.nodes()).extracting(MpDiagramBuilder.Node::id).contains("P:h2", "P:nh3");
      assertThat(MpDiagramBuilder.build(links).edges()).isEmpty();
    }

    @Test
    void missingInternalLink_isADataGap() {
      assertThat(MpBoundaryChecker.check(plan()))
          .anyMatch(i -> i.code().equals("HYDROGEN_TO_AMMONIA_LINK_MISSING"));
    }

    @Test
    void sameFuelInBothProcesses_orPrecursorFromSameProcess_isDoubleCountingRisk() {
      Map<String, Field> f = plan();
      user(f, MpFieldKey.SOURCE_STREAMS, "[{\"processKey\":\"P:h2\",\"kind\":\"FUEL\",\"name\":\"Natural gas\"},"
          + "{\"processKey\":\"P:nh3\",\"kind\":\"FUEL\",\"name\":\"Natural gas\"}]");
      user(f, MpFieldKey.PRECURSORS, "[{\"processKey\":\"P:nh3\",\"cn\":\"2804 10 00\",\"category\":\"HYDROGEN\","
          + "\"source\":\"INTERNAL_PROCESS\",\"sourceProcessKey\":\"P:nh3\"}]");
      List<String> codes = MpBoundaryChecker.check(f).stream().map(Issue::code).toList();
      assertThat(codes).contains("SOURCE_STREAM_IN_SEVERAL_PROCESSES", "PRECURSOR_FROM_SAME_PROCESS");
    }

    @Test
    void hydrogenRoutes_includeElectrolysisUnderCrossSectoralRules() {
      Map<String, Field> f = new LinkedHashMap<>();
      user(f, MpFieldKey.GOODS, "[{\"cn\":\"2804 10 00\"}]");
      user(f, MpFieldKey.PROCESSES, "[{\"key\":\"P:el\",\"name\":\"Hydrogen Chlor-Alkali electrolysis\","
          + "\"category\":\"HYDROGEN\",\"routes\":[\"H2_CHLOR_ALKALI\"],\"outputs\":[{\"cn\":\"2804 10 00\"}]}]");
      assertThat(status(f, MpFieldKey.HYDROGEN_USE)).isEqualTo(Status.ASK);
      // Hydrogen is in Annex II of Reg. 2023/956 (direct only).
      assertThat(status(f, MpFieldKey.ELECTRICITY_CONSUMPTION)).isEqualTo(Status.NOT_APPLICABLE);
      assertThat(MpBoundaryChecker.check(f)).noneMatch(i -> i.code().equals("PROCESS_ROUTE_MISSING"));
    }
  }

  @Nested
  class Electricity {
    @Test
    void electricityAsGood_importQuestions() {
      Map<String, Field> f = new LinkedHashMap<>();
      user(f, MpFieldKey.GOODS, "[{\"cn\":\"2716 00 00\"}]");
      assertThat(status(f, MpFieldKey.ELECTRICITY_IMPORT_METHOD)).isEqualTo(Status.ASK);
      assertThat(status(f, MpFieldKey.ELECTRICITY_IMPORT_EVIDENCE)).isEqualTo(Status.NOT_APPLICABLE);
      user(f, MpFieldKey.ELECTRICITY_IMPORT_METHOD, "\"ACTUAL\"");
      assertThat(status(f, MpFieldKey.ELECTRICITY_IMPORT_EVIDENCE)).isEqualTo(Status.ASK);
      assertThat(MpCnClassifier.functionalUnit("2716 00 00")).isEqualTo("kWh");
    }

    @Test
    void purchasedElectricityForOtherGoods_noElectricityImportQuestions() {
      Map<String, Field> f = prefill(SITE_A, cementGrindingOnly(8, SITE_A));
      assertThat(f.get(MpFieldKey.ELECTRICITY_AS_GOOD.key()).value().asBoolean()).isFalse();
      assertThat(status(f, MpFieldKey.ELECTRICITY_IMPORT_METHOD)).isEqualTo(Status.NOT_APPLICABLE);
      assertThat(status(f, MpFieldKey.ELECTRICITY_IMPORT_EVIDENCE)).isEqualTo(Status.NOT_APPLICABLE);
      // Consumed electricity is still asked for indirect emissions of cement.
      assertThat(status(f, MpFieldKey.ELECTRICITY_CONSUMPTION)).isEqualTo(Status.CONFIRM);
    }
  }

  // ------------------------------------------------------------------ permissions

  @Nested
  class SitesAndCompanies {
    @Test
    void twoSites_noCrossSitePrefill() {
      List<CalcSource> calcs = List.of(
          steelEaf(11, SITE_A).build(),
          cementGrindingOnly(12, SITE_B).build(),
          new Calc(13, COMPANY, "Aluminium").add("CBAM_PRODUCT_ENTRY",
              "{\"cn_code\":\"7606 11 99\",\"product_name\":\"Lim\"}").build(),
          new Calc(14, OTHER_COMPANY, "Cement").site(SITE_A).add("CBAM_PRODUCT_ENTRY",
              "{\"cn_code\":\"2523 29 00\"}").build());
      PrefillResult r = new MpPrefillEngine(M).prefill(
          new SourceData(MpFixtures.site(SITE_A), calcs, null, null, null));
      assertThat(r.usedCalculationIds()).containsExactly(11L);
      assertThat(r.skipped()).extracting(s -> s.calculationId() + ":" + s.reason())
          .containsExactlyInAnyOrder("12:OTHER_INSTALLATION", "13:NO_INSTALLATION_LINK",
              "14:OTHER_COMPANY");
      String goods = r.fields().get(MpFieldKey.GOODS.key()).value().toString();
      assertThat(goods).contains("7208 51 20").doesNotContain("2523").doesNotContain("7606");
      assertThat(r.fields().get(MpFieldKey.INSTALLATION_NAME.key()).value().asText())
          .isEqualTo("Plant " + SITE_A);
    }

    @Test
    void documentedLink_allowsOldCategoryAsSuggestionOnly() {
      Calc old = new Calc(15, COMPANY, "Aluminium").linked()
          .add("CBAM_PRODUCT_ENTRY", "{\"cn_code\":\"7606 11 99\",\"product_name\":\"Lim\"}");
      Map<String, Field> f = prefill(SITE_A, old);
      assertThat(f.get(MpFieldKey.GOODS.key()).origin()).isEqualTo(MpOrigin.SUGGESTION);
      assertThat(f.get(MpFieldKey.GOODS.key()).value().toString()).contains("7606 11 99");
    }

    @Test
    void installationOfAnotherCompany_isRejected() {
      var foreign = new com.cbam.backend.monitoringplan.model.MpRecords.Site(COMPANY, "X", null,
          null, null, SITE_A, OTHER_COMPANY, "Foreign", null, null, null, null, null, null);
      assertThatThrownBy(() -> new MpPrefillEngine(M)
          .prefill(new SourceData(foreign, List.of(), null, null, null)))
          .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void conflictingSources_areNotSilentlyMerged() {
      Calc a = cementGrindingOnly(16, SITE_A);
      Calc b = new Calc(17, COMPANY, "Cement").site(SITE_A)
          .add("CBAM_PRODUCT_ENTRY", "{\"product_name\":\"CEM II\",\"cn_code\":\"2523 29 00\",\"klinker_udio_posto\":\"75\"}");
      Map<String, Field> f = prefill(SITE_A, a, b);
      assertThat(f.get(MpFieldKey.GOODS.key()).conflict()).isTrue();
      assertThat(status(f, MpFieldKey.GOODS)).isEqualTo(Status.CONFLICT);
    }
  }

  // ------------------------------------------------------------------ versions and snapshots

  @Nested
  class ConfirmationAndVersions {
    @Test
    void editingTheCalculatorAfterConfirmation_doesNotChangeTheConfirmedDocument() {
      Calc calc = cementGrindingOnly(21, SITE_A);
      Map<String, Field> draft = prefill(SITE_A, calc);
      // Confirm every prefilled field and answer the rest.
      List<Patch> patches = new ArrayList<>();
      for (QuestionState q : MpApplicabilityEngine.evaluate(draft)) {
        if (q.status() == Status.CONFIRM) {
          patches.add(new Patch(q.key(), null, true));
        } else if (q.status() == Status.ASK) {
          patches.add(new Patch(q.key(), json("\"Described in procedure P-" + q.element() + "\""), true));
        }
      }
      draft = MpPlanLogic.applyPatches(draft, patches);
      List<Link> links = MpLinkDeriver.derive(draft, Set.of());
      Set<String> confirmed = links.stream().map(Link::key).collect(Collectors.toSet());
      links = MpLinkDeriver.derive(draft, confirmed);
      List<Issue> issues = MpBoundaryChecker.check(draft);
      assertThat(MpPlanLogic.blockers(MpApplicabilityEngine.evaluate(draft), issues, links)).isEmpty();

      Map<String, Field> v1 = MpPlanLogic.withDateAndVersion(draft, LocalDate.of(2026, 11, 23), 1);
      String snapshot = MpPlanLogic.snapshot(M, 1, COMPANY, SITE_A, 1, v1, links, issues,
          "2026-11-23T12:00:00Z");
      String frozen = snapshot;

      // The calculator is edited afterwards: other supplier.
      calc.replace("CE_PRECURSOR_ENTRY", "{\"process_id\":\"P1\",\"kategorija\":\"CEMENT_CLINKER\","
          + "\"cn_code\":\"2523 10 00\",\"izvor\":\"PURCHASED\",\"drzava\":\"Croatia\",\"postrojenje\":\"Other Clinker\"}");
      Map<String, Field> fresh = prefill(SITE_A, calc);
      Map<String, Field> next = MpPlanLogic.mergeRefresh(v1, fresh);

      assertThat(snapshot).isEqualTo(frozen);
      assertThat(MpPlanLogic.snapshotValues(M, snapshot).get(MpFieldKey.PRECURSORS.key()).toString())
          .contains("Clinker Works Beočin").doesNotContain("Other Clinker");
      // The draft shows the change as a conflict to resolve, never silently.
      Field pre = next.get(MpFieldKey.PRECURSORS.key());
      assertThat(pre.conflict()).isTrue();
      assertThat(pre.confirmed()).isFalse();
      assertThat(pre.value().toString()).contains("Clinker Works Beočin");
      assertThat(pre.conflicts()).hasSize(2);
      assertThatThrownBy(() -> MpPlanLogic.applyPatches(next,
          List.of(new Patch(MpFieldKey.PRECURSORS.key(), null, true))))
          .isInstanceOf(IllegalArgumentException.class);

      // User resolves -> new version, comparison shows the change.
      Map<String, Field> resolved = MpPlanLogic.applyPatches(next, List.of(new Patch(
          MpFieldKey.PRECURSORS.key(), pre.conflicts().get(1).value(), true)));
      Map<String, JsonNode> after = new LinkedHashMap<>();
      resolved.values().forEach(x -> after.put(x.key(), x.value()));
      List<MpPlanLogic.Diff> diff = MpPlanLogic.compare(MpPlanLogic.snapshotValues(M, snapshot), after);
      assertThat(diff).extracting(MpPlanLogic.Diff::key).containsExactly(MpFieldKey.PRECURSORS.key());
      assertThat(M.valueToTree(diff).toString()).contains("Other Clinker");
    }

    @Test
    void userValuesAreNeverOverwrittenByRefresh() {
      Map<String, Field> draft = prefill(SITE_A, cementGrindingOnly(22, SITE_A));
      draft = MpPlanLogic.applyPatches(draft, List.of(new Patch(MpFieldKey.INSTALLATION_NAME.key(),
          json("\"Cementara Sjever\""), null)));
      Map<String, Field> next = MpPlanLogic.mergeRefresh(draft, prefill(SITE_A, cementGrindingOnly(22, SITE_A)));
      assertThat(next.get(MpFieldKey.INSTALLATION_NAME.key()).value().asText()).isEqualTo("Cementara Sjever");
      assertThat(next.get(MpFieldKey.INSTALLATION_NAME.key()).origin()).isEqualTo(MpOrigin.USER);
    }

    @Test
    void cannotConfirmWithOpenRequiredItems() {
      Map<String, Field> draft = prefill(SITE_A, cementGrindingOnly(23, SITE_A));
      assertThat(MpPlanLogic.blockers(MpApplicabilityEngine.evaluate(draft),
          MpBoundaryChecker.check(draft), MpLinkDeriver.derive(draft, Set.of())))
          .extracting(MpPlanLogic.ConfirmBlocker::subject)
          .contains(MpFieldKey.PRECURSORS_MASS_TRACKING.key(), MpFieldKey.CONTROL_RECORDS.key());
      assertThat(MpPlanLogic.openItems(MpApplicabilityEngine.evaluate(draft))).isNotEmpty();
    }

    @Test
    void unknownFieldsAreRejected() {
      assertThatThrownBy(() -> MpPlanLogic.applyPatches(new LinkedHashMap<>(),
          List.of(new Patch("free.text", json("1"), null))))
          .isInstanceOf(IllegalArgumentException.class);
    }
  }

  // ------------------------------------------------------------------ A.5 coverage

  @Test
  void all22ElementsOfAnnexIIA5_areMappedToAtLeastOneField() {
    assertThat(MpElement.values()).hasSize(22);
    Set<Integer> mapped = new HashSet<>();
    for (MpFieldKey k : MpFieldKey.values()) {
      mapped.add(k.element().number());
    }
    for (int i = 1; i <= 22; i++) {
      assertThat(mapped).as("element %d", i).contains(i);
    }
    assertThat(MpElement.of(13).group()).isEqualTo(MpGroup.PROCESSES_BOUNDARIES);
  }

  @Test
  void everyPrefilledValueHasASource() {
    Map<String, Field> f = prefill(SITE_A, cementOwnClinker(31, SITE_A), steelEaf(32, SITE_A));
    for (Field x : f.values()) {
      assertThat(x.sources()).as(x.key()).isNotEmpty();
    }
  }
}
