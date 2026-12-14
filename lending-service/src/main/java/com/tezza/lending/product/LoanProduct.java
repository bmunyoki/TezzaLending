package com.tezza.lending.product;

import com.tezza.lending.common.DomainException;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Clock;
import java.time.LocalDateTime;

@Entity
@Table(name = "loan_products")
public class LoanProduct {

    public enum TenureUnit {
        DAYS,
        MONTHS
    }

    public enum ServiceFeeTiming {
        ORIGINATION,
        DISBURSEMENT
    }

    public enum DailyFeeCondition {
        OUTSTANDING,
        OVERDUE
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 120)
    private String name;

    @Column(name = "min_tenure", nullable = false)
    private int minTenure;

    @Column(name = "max_tenure", nullable = false)
    private int maxTenure;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "tenure_unit", nullable = false, length = 16)
    private TenureUnit tenureUnit;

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
    private ServiceFeeTiming serviceFeeTiming;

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
    private DailyFeeCondition dailyFeeCondition;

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

    @Column(name = "created_at",
            nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected LoanProduct() {
    }

    public LoanProduct(
            String name,
            int minTenure,
            int maxTenure,
            TenureUnit tenureUnit,
            FeeAmount serviceFee,
            ServiceFeeTiming serviceFeeTiming,
            FeeAmount dailyFee,
            DailyFeeCondition dailyFeeCondition,
            int dailyFeeAfterDueDays,
            FeeAmount lateFee,
            int lateFeeAfterDueDays
    ) {

        if (name == null || name.isBlank() ||
                name.trim().length() > 120) {
            throw DomainException.invalid(
                "A valid product name is required"
            );
        }

        if (minTenure <= 0 || maxTenure < minTenure) {
            throw DomainException.invalid(
                "Invalid product tenure range"
            );
        }

        if (tenureUnit == null ||
                serviceFee == null ||
                serviceFeeTiming == null ||
                dailyFee == null ||
                dailyFeeCondition == null ||
                lateFee == null) {
            throw DomainException.invalid(
                "Product configuration is incomplete"
            );
        }

        if (dailyFeeAfterDueDays < 0 ||
                lateFeeAfterDueDays < 0) {
            throw DomainException.invalid(
                "Fee trigger days cannot be negative"
            );
        }

        if (dailyFeeCondition == DailyFeeCondition.OUTSTANDING
                && dailyFeeAfterDueDays != 0) {
            throw DomainException.invalid(
                "An outstanding daily fee cannot have an overdue trigger"
            );
        }

        this.name = name.trim();
        this.minTenure = minTenure;
        this.maxTenure = maxTenure;
        this.tenureUnit = tenureUnit;
        this.serviceFee = serviceFee;
        this.serviceFeeTiming = serviceFeeTiming;
        this.dailyFee = dailyFee;
        this.dailyFeeCondition = dailyFeeCondition;
        this.dailyFeeAfterDueDays = dailyFeeAfterDueDays;
        this.lateFee = lateFee;
        this.lateFeeAfterDueDays = lateFeeAfterDueDays;
        this.createdAt = LocalDateTime.now(Clock.systemUTC());
    }

    public boolean isFixedTenure() {
        return minTenure == maxTenure;
    }

    public void validateTenure(int requestedTenure) {

        if (requestedTenure < minTenure ||
                requestedTenure > maxTenure) {
            throw DomainException.invalid(
                "Requested tenure must be between "
                    + minTenure + " and "
                    + maxTenure + " "
                    + tenureUnit.name().toLowerCase(
                        java.util.Locale.ROOT
                    )
            );
        }
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getMinTenure() {
        return minTenure;
    }

    public int getMaxTenure() {
        return maxTenure;
    }

    public TenureUnit getTenureUnit() {
        return tenureUnit;
    }

    public FeeAmount getServiceFee() {
        return serviceFee;
    }

    public ServiceFeeTiming getServiceFeeTiming() {
        return serviceFeeTiming;
    }

    public FeeAmount getDailyFee() {
        return dailyFee;
    }

    public DailyFeeCondition getDailyFeeCondition() {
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
