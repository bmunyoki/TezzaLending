CREATE TABLE customers (
    id BIGINT NOT NULL AUTO_INCREMENT,

    full_name VARCHAR(150) NOT NULL,
    phone_number VARCHAR(20) NOT NULL,
    email VARCHAR(150) NOT NULL,

    segment VARCHAR(20) NOT NULL,
    monthly_income DECIMAL(15, 2) NOT NULL,
    credit_limit DECIMAL(15, 2) NOT NULL,

    billing_day INT NULL,
    preferred_channel VARCHAR(16) NOT NULL,

    created_at DATETIME(6) NOT NULL,

    PRIMARY KEY (id),

    CONSTRAINT uq_customers_phone
        UNIQUE (phone_number),

    CONSTRAINT chk_customers_credit_limit
        CHECK (credit_limit >= 0),

    CONSTRAINT chk_customers_income
        CHECK (monthly_income >= 0),

    CONSTRAINT chk_customers_billing_day
        CHECK (billing_day BETWEEN 1 AND 28)
);