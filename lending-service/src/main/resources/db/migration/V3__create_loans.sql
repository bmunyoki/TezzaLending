CREATE TABLE loans (
    id BIGINT NOT NULL AUTO_INCREMENT,

    customer_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,

    principal DECIMAL(15, 2) NOT NULL,

    tenure INT NOT NULL,
    tenure_unit VARCHAR(16) NOT NULL,

    structure VARCHAR(16) NOT NULL,
    billing_cycle VARCHAR(16) NOT NULL,
    billing_day INT NULL,

    status VARCHAR(20) NOT NULL,

    service_fee_mode VARCHAR(16) NOT NULL,
    service_fee_value DECIMAL(15, 4) NOT NULL,
    service_fee_timing VARCHAR(32) NOT NULL,

    daily_fee_mode VARCHAR(16) NOT NULL,
    daily_fee_value DECIMAL(15, 4) NOT NULL,
    daily_fee_condition VARCHAR(32) NOT NULL,
    daily_fee_after_due_days INT NOT NULL,

    late_fee_mode VARCHAR(16) NOT NULL,
    late_fee_value DECIMAL(15, 4) NOT NULL,
    late_fee_after_due_days INT NOT NULL,

    origination_date DATE NOT NULL,
    created_at DATETIME(6) NOT NULL,

    PRIMARY KEY (id),

    CONSTRAINT fk_loans_customer
        FOREIGN KEY (customer_id)
        REFERENCES customers (id),

    CONSTRAINT fk_loans_product
        FOREIGN KEY (product_id)
        REFERENCES loan_products (id),

    CONSTRAINT chk_loans_principal
        CHECK (principal > 0),

    CONSTRAINT chk_loans_tenure
        CHECK (tenure > 0),

    CONSTRAINT chk_loans_billing
        CHECK (
            (billing_cycle = 'INDIVIDUAL'
                AND billing_day IS NULL)
            OR
            (billing_cycle = 'CONSOLIDATED'
                AND billing_day IS NOT NULL
                AND billing_day BETWEEN 1 AND 28)
        ),

    INDEX idx_loans_customer_status (customer_id, status),

    INDEX idx_loans_status (status)
);


CREATE TABLE loan_installments (
    id BIGINT NOT NULL AUTO_INCREMENT,

    loan_id BIGINT NOT NULL,
    installment_number INT NOT NULL,

    due_date DATE NOT NULL,

    principal_due DECIMAL(15, 2) NOT NULL,
    principal_paid DECIMAL(15, 2) NOT NULL DEFAULT 0,

    fee_due DECIMAL(15, 2) NOT NULL DEFAULT 0,
    fee_paid DECIMAL(15, 2) NOT NULL DEFAULT 0,

    PRIMARY KEY (id),

    CONSTRAINT fk_installments_loan
        FOREIGN KEY (loan_id)
        REFERENCES loans (id),

    CONSTRAINT uq_loan_installment_number
        UNIQUE (loan_id, installment_number),

    CONSTRAINT chk_installment_principal
        CHECK (
            principal_due > 0
            AND principal_paid >= 0
            AND principal_paid <= principal_due
        ),

    CONSTRAINT chk_installment_fee
        CHECK (
            fee_due >= 0
            AND fee_paid >= 0
            AND fee_paid <= fee_due
        ),

    INDEX idx_installments_due_date (due_date)
);