package com.tezza.lending.product;

import com.tezza.lending.common.DomainException;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Embeddable
public class FeeAmount {

    public enum Mode {
        FIXED,
        PERCENTAGE
    }

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 16)
    private Mode mode;

    @Column(nullable = false, precision = 15, scale = 4)
    private BigDecimal value;

    protected FeeAmount() {
    }

    public FeeAmount(Mode mode, BigDecimal value) {

        if (mode == null || value == null) {
            throw DomainException.invalid(
                "Fee mode and value are required"
            );
        }

        if (value.signum() < 0) {
            throw DomainException.invalid(
                "Fee value cannot be negative"
            );
        }

        if (mode == Mode.PERCENTAGE &&
                value.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw DomainException.invalid(
                "Percentage fee cannot exceed 100"
            );
        }

        int maximumScale = mode == Mode.FIXED ? 2 : 4;

        if (value.stripTrailingZeros().scale() > maximumScale) {
            throw DomainException.invalid(
                "Fee value has too many decimal places"
            );
        }

        if (value.compareTo(
                new BigDecimal("99999999999.9999")) > 0) {
            throw DomainException.invalid(
                "Fee value exceeds the supported maximum"
            );
        }

        this.mode = mode;
        this.value = value;
    }

    public BigDecimal calculate(BigDecimal baseAmount) {

        if (baseAmount == null || baseAmount.signum() < 0) {
            throw DomainException.invalid(
                "Fee calculation requires a non-negative amount"
            );
        }

        return switch (mode) {

            case FIXED ->
                value.setScale(2, RoundingMode.HALF_UP);

            case PERCENTAGE ->
                baseAmount.multiply(value)
                    .divide(
                        BigDecimal.valueOf(100),
                        2,
                        RoundingMode.HALF_UP
                    );
        };
    }

    public Mode getMode() {
        return mode;
    }

    public BigDecimal getValue() {
        return value;
    }
}
