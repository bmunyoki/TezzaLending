CREATE TABLE loan_products (
    id BIGINT NOT NULL AUTO_INCREMENT,

    name VARCHAR(120) NOT NULL,

    min_tenure INT NOT NULL,
    max_tenure INT NOT NULL,
    tenure_unit VARCHAR(16) NOT NULL,

    service_fee_mode VARCHAR(16) NOT NULL,
    service_fee_value DECIMAL(15, 4) NOT NULL,
    service_fee_timing VARCHAR(32) NOT NULL,

    daily_fee_mode VARCHAR(16) NOT NULL,
    daily_fee_value DECIMAL(15, 4) NOT NULL,
    daily_fee_condition VARCHAR(32) NOT NULL,
    daily_fee_after_due_days INT NOT NULL DEFAULT 0,

    late_fee_mode VARCHAR(16) NOT NULL,
    late_fee_value DECIMAL(15, 4) NOT NULL,
    late_fee_after_due_days INT NOT NULL DEFAULT 0,

    created_at DATETIME(6) NOT NULL,

    PRIMARY KEY (id),

    CONSTRAINT uq_loan_products_name
        UNIQUE (name),

    CONSTRAINT chk_product_tenure
        CHECK (
            min_tenure > 0
            AND max_tenure >= min_tenure
        ),

    CONSTRAINT chk_product_fee_values
        CHECK (
            service_fee_value >= 0
            AND daily_fee_value >= 0
            AND late_fee_value >= 0
        ),

    CONSTRAINT chk_product_fee_trigger_days
        CHECK (
            daily_fee_after_due_days >= 0
            AND late_fee_after_due_days >= 0
        )
);
