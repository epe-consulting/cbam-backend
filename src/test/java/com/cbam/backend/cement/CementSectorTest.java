package com.cbam.backend.cement;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cbam.backend.ironsteel.SteelFixtures;
import com.cbam.backend.ironsteel.SteelSector;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Category detection (spec §3.1): only 'Cement' / 'CEMENT' routes to the cement calculator. */
class CementSectorTest {

  @Test
  void detectsCementOnly() {
    assertTrue(CementSector.isCementCalculation(
        List.of(SteelFixtures.answer(1, "CBAM_PRODUCT_CATEGORY", "Cement"))));
    assertTrue(CementSector.isCementCalculation(
        List.of(SteelFixtures.answer(1, "CBAM_PRODUCT_CATEGORY", " CEMENT "))));
    assertFalse(CementSector.isCementCalculation(
        List.of(SteelFixtures.answer(1, "CBAM_PRODUCT_CATEGORY", "Aluminium"))));
    assertFalse(CementSector.isCementCalculation(
        List.of(SteelFixtures.answer(1, "CBAM_PRODUCT_CATEGORY", "Iron and Steel"))));
    assertFalse(CementSector.isCementCalculation(List.of()));
    // latest answer wins
    assertFalse(CementSector.isCementCalculation(List.of(
        SteelFixtures.answer(1, "CBAM_PRODUCT_CATEGORY", "Cement"),
        SteelFixtures.answer(2, "CBAM_PRODUCT_CATEGORY", "Aluminium"))));
    // cement is never detected as steel
    assertFalse(SteelSector.isSteelCalculation(
        List.of(SteelFixtures.answer(1, "CBAM_PRODUCT_CATEGORY", "Cement"))));
  }
}
