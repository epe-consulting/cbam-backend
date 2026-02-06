-- Allow FE to validate before Next: block and show errors when required questions are empty.
ALTER TABLE question
    ADD COLUMN IF NOT EXISTS required BOOLEAN NOT NULL DEFAULT TRUE;

COMMENT ON COLUMN question.required IS 'If true, answer must be present before advancing to next step (FE validation).';
