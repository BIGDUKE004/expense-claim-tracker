CREATE TABLE audit_trail (
                             id         BIGSERIAL PRIMARY KEY,
                             event_type VARCHAR(50) NOT NULL,
                             claim_id   BIGINT      NOT NULL,
                             payload    TEXT        NOT NULL,
                             created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_audit_claim ON audit_trail (claim_id);