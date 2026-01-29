CREATE TABLE cbam_reports (
                              id BIGSERIAL PRIMARY KEY,
                              calculation_id BIGINT NOT NULL,

                              status VARCHAR(30) NOT NULL,                -- draft, generated, shared

                              generated_at TIMESTAMP(6) NULL,
                              file_url TEXT NULL,                         -- blob URL or storage reference

                              report_payload_snapshot JSONB NOT NULL,      -- full snapshot used to build PDF

                              created_by_user_id BIGINT NOT NULL,
                              created_at TIMESTAMP(6) NOT NULL DEFAULT NOW(),

                              CONSTRAINT fk_cbam_reports_calculation_id
                                  FOREIGN KEY (calculation_id) REFERENCES cbam_calculations(id)
                                      ON DELETE CASCADE,

                              CONSTRAINT fk_cbam_reports_created_by_user_id
                                  FOREIGN KEY (created_by_user_id) REFERENCES users(id),

                              CONSTRAINT ck_cbam_reports_status
                                  CHECK (status IN ('draft', 'generated', 'shared')),

    -- If generated/shared, file_url should exist (soft rule)
                              CONSTRAINT ck_cbam_reports_file_url_when_ready
                                  CHECK (
                                      status = 'draft'
                                          OR (file_url IS NOT NULL AND LENGTH(TRIM(file_url)) > 0)
                                      ),

    -- If generated/shared, generated_at should exist
                              CONSTRAINT ck_cbam_reports_generated_at_when_ready
                                  CHECK (
                                      status = 'draft'
                                          OR generated_at IS NOT NULL
                                      )
);

CREATE INDEX idx_cbam_reports_calculation_id ON cbam_reports(calculation_id);
CREATE INDEX idx_cbam_reports_status ON cbam_reports(status);
CREATE INDEX idx_cbam_reports_created_at ON cbam_reports(created_at);

-- Optional but useful: 1 latest report per calculation by time, not enforced
-- You can query ORDER BY created_at DESC LIMIT 1.

CREATE TABLE cbam_report_shares (
                                    id BIGSERIAL PRIMARY KEY,
                                    report_id BIGINT NOT NULL,

                                    shared_with_email VARCHAR(255) NOT NULL,
                                    shared_with_org_name VARCHAR(255) NULL,

                                    access_token_hash VARCHAR(255) NULL,        -- store hash only, never raw token

                                    expires_at TIMESTAMP(6) NULL,
                                    created_at TIMESTAMP(6) NOT NULL DEFAULT NOW(),

                                    CONSTRAINT fk_cbam_report_shares_report_id
                                        FOREIGN KEY (report_id) REFERENCES cbam_reports(id)
                                            ON DELETE CASCADE
);

CREATE INDEX idx_cbam_report_shares_report_id ON cbam_report_shares(report_id);
CREATE INDEX idx_cbam_report_shares_shared_with_email ON cbam_report_shares(shared_with_email);
CREATE INDEX idx_cbam_report_shares_expires_at ON cbam_report_shares(expires_at);


CREATE UNIQUE INDEX uk_cbam_report_shares_access_token_hash
    ON cbam_report_shares(access_token_hash)
    WHERE access_token_hash IS NOT NULL;

CREATE TABLE cbam_audit_events (
                                   id BIGSERIAL PRIMARY KEY,

                                   company_id BIGINT NOT NULL,
                                   user_id BIGINT NOT NULL,
                                   calculation_id BIGINT NULL,

                                   event_type VARCHAR(50) NOT NULL,
                                   event_payload JSONB NULL,

                                   created_at TIMESTAMP(6) NOT NULL DEFAULT NOW(),

                                   CONSTRAINT fk_cbam_audit_events_company_id
                                       FOREIGN KEY (company_id) REFERENCES companies(id)
                                           ON DELETE CASCADE,

                                   CONSTRAINT fk_cbam_audit_events_user_id
                                       FOREIGN KEY (user_id) REFERENCES users(id),

                                   CONSTRAINT fk_cbam_audit_events_calculation_id
                                       FOREIGN KEY (calculation_id) REFERENCES cbam_calculations(id)
                                           ON DELETE SET NULL,

                                   CONSTRAINT ck_cbam_audit_events_event_type
                                       CHECK (event_type IN (
                                                             'created_calc',
                                                             'updated_answer',
                                                             'changed_status',
                                                             'generated_report',
                                                             'shared_report'
                                           ))
);

CREATE INDEX idx_cbam_audit_events_company_id ON cbam_audit_events(company_id);
CREATE INDEX idx_cbam_audit_events_user_id ON cbam_audit_events(user_id);
CREATE INDEX idx_cbam_audit_events_calculation_id ON cbam_audit_events(calculation_id);
CREATE INDEX idx_cbam_audit_events_event_type ON cbam_audit_events(event_type);
CREATE INDEX idx_cbam_audit_events_created_at ON cbam_audit_events(created_at);

-- If you query inside payload often
CREATE INDEX idx_cbam_audit_events_payload_gin
    ON cbam_audit_events USING GIN (event_payload);
