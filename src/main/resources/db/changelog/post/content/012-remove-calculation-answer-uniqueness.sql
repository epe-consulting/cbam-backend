-- Allow multiple calculation_answer rows per (calculation_id, question_id) so we can store multiple fuel entries for the fuel step.
DROP INDEX IF EXISTS ux_calc_answer_once;
DROP INDEX IF EXISTS ux_calc_answer_once_value;
