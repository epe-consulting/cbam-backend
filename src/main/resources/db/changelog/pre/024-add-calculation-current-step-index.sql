-- ============================================================
-- 024: Add index for calculation current_step
-- ============================================================

CREATE INDEX IF NOT EXISTS ix_calculation_current_step
    ON calculation(current_step);
