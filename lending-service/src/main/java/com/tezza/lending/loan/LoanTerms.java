package com.tezza.lending.loan;

import com.tezza.lending.product.FeeAmount;
import com.tezza.lending.product.LoanProduct;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Embeddable
public class LoanTerms {

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "tenure_unit", nullable = false, length = 16)
    private LoanProduct.TenureUnit tenureUnit;

    @Embedded
    @AttributeOverrides({
        @AttributeOverride(
            name = "mode",
            column = @Column(
                name = "service_fee_mode",
                nullable = false,
                length = 16
            )
        ),
        @AttributeOverride(
            name = "value",
            column = @Column(
                name = "service_fee_value",
                nullable = false,
                precision = 15,
                scale = 4
            )
        )
    })
    private FeeAmount serviceFee;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "service_fee_timing",
            nullable = false, length = 32)
    private LoanProduct.ServiceFeeTiming serviceFeeTiming;

    @Embedded
    @AttributeOverrides({
        @AttributeOverride(
            name = "mode",
            column = @Column(
                name = "daily_fee_mode",
                nullable = false,
                length = 16
            )
        ),
        @AttributeOverride(
            name = "value",
            column = @Column(
                name = "daily_fee_value",
                nullable = false,
                precision = 15,
                scale = 4
            )
        )
    })
    private FeeAmount dailyFee;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "daily_fee_condition",
            nullable = false, length = 32)
    private LoanProduct.DailyFeeCondition dailyFeeCondition;

    @Column(name = "daily_fee_after_due_days", nullable = false)
    private int dailyFeeAfterDueDays;

    @Embedded
    @AttributeOverrides({
        @AttributeOverride(
            name = "mode",
            column = @Column(
                name = "late_fee_mode",
                nullable = false,
                length = 16
            )
        ),
        @AttributeOverride(
            name = "value",
            column = @Column(
                name = "late_fee_value",
                nullable = false,
                precision = 15,
                scale = 4
            )
        )
    })
    private FeeAmount lateFee;

    @Column(name = "late_fee_after_due_days", nullable = false)
    private int lateFeeAfterDueDays;

    protected LoanTerms() {
    }

    public LoanTerms(LoanProduct product) {

        this.tenureUnit = product.getTenureUnit();

        this.serviceFee = copy(product.getServiceFee());
        this.serviceFeeTiming = product.getServiceFeeTiming();

        this.dailyFee = copy(product.getDailyFee());
        this.dailyFeeCondition = product.getDailyFeeCondition();
        this.dailyFeeAfterDueDays =
            product.getDailyFeeAfterDueDays();

        this.lateFee = copy(product.getLateFee());
        this.lateFeeAfterDueDays =
            product.getLateFeeAfterDueDays();
    }

    private static FeeAmount copy(FeeAmount fee) {
        return new FeeAmount(
            fee.getMode(),
            fee.getValue()
        );
    }

    public LoanProduct.TenureUnit getTenureUnit() {
        return tenureUnit;
    }

    public FeeAmount getServiceFee() {
        return serviceFee;
    }

    public LoanProduct.ServiceFeeTiming getServiceFeeTiming() {
        return serviceFeeTiming;
    }

    public FeeAmount getDailyFee() {
        return dailyFee;
    }

    public LoanProduct.DailyFeeCondition getDailyFeeCondition() {
        return dailyFeeCondition;
    }

    public int getDailyFeeAfterDueDays() {
        return dailyFeeAfterDueDays;
    }

    public FeeAmount getLateFee() {
        return lateFee;
    }

    public int getLateFeeAfterDueDays() {
        return lateFeeAfterDueDays;
    }
}