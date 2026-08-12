CREATE TABLE credit_applications (
    id              UUID            NOT NULL,
    customer_id     UUID            NOT NULL,
    requested_amount NUMERIC(19, 2) NOT NULL,
    currency        VARCHAR(3)      NOT NULL,
    term_months     INT             NOT NULL,
    purpose         VARCHAR(500)    NOT NULL,
    status          VARCHAR(20)     NOT NULL,
    rejection_reason VARCHAR(1000),
    created_at      TIMESTAMP       NOT NULL,
    updated_at      TIMESTAMP       NOT NULL,
    CONSTRAINT pk_credit_applications PRIMARY KEY (id)
);

CREATE TABLE loans (
    id                  UUID            NOT NULL,
    application_id      UUID            NOT NULL,
    customer_id         UUID            NOT NULL,
    principal_amount    NUMERIC(19, 2)  NOT NULL,
    currency            VARCHAR(3)      NOT NULL,
    annual_interest_rate NUMERIC(10, 6) NOT NULL,
    term_months         INT             NOT NULL,
    status              VARCHAR(30)     NOT NULL,
    disbursed_at        TIMESTAMP,
    created_at          TIMESTAMP       NOT NULL,
    updated_at          TIMESTAMP       NOT NULL,
    CONSTRAINT pk_loans PRIMARY KEY (id),
    CONSTRAINT fk_loans_application FOREIGN KEY (application_id) REFERENCES credit_applications (id)
);

CREATE TABLE installments (
    id               UUID            NOT NULL,
    loan_id          UUID            NOT NULL,
    number           INT             NOT NULL,
    due_date         DATE            NOT NULL,
    principal_amount NUMERIC(19, 2)  NOT NULL,
    interest_amount  NUMERIC(19, 2)  NOT NULL,
    total_amount     NUMERIC(19, 2)  NOT NULL,
    paid_amount      NUMERIC(19, 2)  NOT NULL DEFAULT 0,
    status           VARCHAR(20)     NOT NULL,
    CONSTRAINT pk_installments PRIMARY KEY (id),
    CONSTRAINT fk_installments_loan FOREIGN KEY (loan_id) REFERENCES loans (id),
    CONSTRAINT uq_installments_loan_number UNIQUE (loan_id, number)
);

CREATE TABLE payments (
    id         UUID            NOT NULL,
    loan_id    UUID            NOT NULL,
    amount     NUMERIC(19, 2)  NOT NULL,
    currency   VARCHAR(3)      NOT NULL,
    reference  VARCHAR(100)    NOT NULL,
    applied_at TIMESTAMP       NOT NULL,
    CONSTRAINT pk_payments PRIMARY KEY (id),
    CONSTRAINT fk_payments_loan FOREIGN KEY (loan_id) REFERENCES loans (id),
    CONSTRAINT uq_payments_loan_reference UNIQUE (loan_id, reference)
);

CREATE INDEX idx_credit_applications_customer_id ON credit_applications (customer_id);
CREATE INDEX idx_loans_application_id ON loans (application_id);
CREATE INDEX idx_loans_customer_id ON loans (customer_id);
CREATE INDEX idx_installments_loan_id ON installments (loan_id);
CREATE INDEX idx_payments_loan_id ON payments (loan_id);
