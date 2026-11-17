CREATE TABLE employees (
                           id      BIGSERIAL PRIMARY KEY,
                           name    VARCHAR(100) NOT NULL,
                           email   VARCHAR(255) NOT NULL UNIQUE,
                           role    VARCHAR(20)  NOT NULL CHECK (role IN ('STAFF', 'MANAGER'))
);

CREATE TABLE expense_claims (
                                id              BIGSERIAL PRIMARY KEY,
                                employee_id     BIGINT         NOT NULL REFERENCES employees (id),
                                amount          NUMERIC(15, 2) NOT NULL CHECK (amount > 0),
                                category        VARCHAR(50)    NOT NULL,
                                description     VARCHAR(500),
                                expense_date    DATE           NOT NULL,
                                status          VARCHAR(20)    NOT NULL DEFAULT 'SUBMITTED'
                                    CHECK (status IN ('SUBMITTED', 'APPROVED', 'REJECTED')),
                                decision_reason VARCHAR(500),
                                decided_by      BIGINT REFERENCES employees (id),
                                decided_at      TIMESTAMPTZ,
                                created_at      TIMESTAMPTZ    NOT NULL DEFAULT now()
);

CREATE INDEX idx_claims_status ON expense_claims (status);
CREATE INDEX idx_claims_employee ON expense_claims (employee_id);