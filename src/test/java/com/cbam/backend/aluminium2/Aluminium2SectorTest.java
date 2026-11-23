package com.cbam.backend.aluminium2;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cbam.backend.cement.CementSector;
import com.cbam.backend.ironsteel.SteelFixtures;
import com.cbam.backend.ironsteel.SteelSector;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Exact category detection (spec §3.1, §9): never contains("Aluminium"). */
class Aluminium2SectorTest {

  @Test
  void detectsOnlyTheExactCategory() {
    assertTrue(Aluminium2Sector.isAluminium2Calculation(
        List.of(SteelFixtures.answer(1, "CBAM_PRODUCT_CATEGORY", "Aluminium II"))));
    assertTrue(Aluminium2Sector.isAluminium2Calculation(
        List.of(SteelFixtures.answer(1, "CBAM_PRODUCT_CATEGORY", " aluminium_ii "))));
    assertFalse(Aluminium2Sector.isAluminium2Calculation(
        List.of(SteelFixtures.answer(1, "CBAM_PRODUCT_CATEGORY", "Aluminium"))));
    assertFalse(Aluminium2Sector.isAluminium2Calculation(
        List.of(SteelFixtures.answer(1, "CBAM_PRODUCT_CATEGORY", "Aluminium III"))));
    assertFalse(Aluminium2Sector.isAluminium2Calculation(List.of()));
    assertFalse(Aluminium2Sector.isAluminium2Calculation(null));
  }

  @Test
  void latestAnswerWins_andOtherSectorsDoNotMatch() {
    var answers = List.of(SteelFixtures.answer(1, "CBAM_PRODUCT_CATEGORY", "Aluminium II"),
        SteelFixtures.answer(2, "CBAM_PRODUCT_CATEGORY", "Aluminium"));
    assertFalse(Aluminium2Sector.isAluminium2Calculation(answers));
    var al2 = List.of(SteelFixtures.answer(1, "CBAM_PRODUCT_CATEGORY", "Aluminium II"));
    assertFalse(SteelSector.isSteelCalculation(al2));
    assertFalse(CementSector.isCementCalculation(al2));
  }
}
