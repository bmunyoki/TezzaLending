package com.tezza.lending.product;

import com.tezza.lending.common.DomainException;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class FeeAmountTest {

    @Test
    void calculatesFixedFee() {

        FeeAmount fee = new FeeAmount(
            FeeAmount.Mode.FIXED,
            new BigDecimal("250")
        );

        BigDecimal result = fee.calculate(
            new BigDecimal("10000")
        );

        assertEquals(
            new BigDecimal("250.00"),
            result
        );
    }

    @Test
    void calculatesPercentageFee() {

        FeeAmount fee = new FeeAmount(
            FeeAmount.Mode.PERCENTAGE,
            new BigDecimal("3.5")
        );

        BigDecimal result = fee.calculate(
            new BigDecimal("10000")
        );

        assertEquals(
            new BigDecimal("350.00"),
            result
        );
    }

    @Test
    void roundsPercentageFeeToTwoDecimalPlaces() {

        FeeAmount fee = new FeeAmount(
            FeeAmount.Mode.PERCENTAGE,
            new BigDecimal("2.5")
        );

        BigDecimal result = fee.calculate(
            new BigDecimal("333.33")
        );

        assertEquals(
            new BigDecimal("8.33"),
            result
        );
    }

    @Test
    void rejectsNegativeFee() {

        assertThrows(
            DomainException.class,
            () -> new FeeAmount(
                FeeAmount.Mode.FIXED,
                new BigDecimal("-10")
            )
        );
    }

    @Test
    void rejectsInvalidPercentage() {

        assertThrows(
            DomainException.class,
            () -> new FeeAmount(
                FeeAmount.Mode.PERCENTAGE,
                new BigDecimal("150")
            )
        );
    }

    @Test
    void rejectsFractionalCentsForFixedFee() {

        assertThrows(
            DomainException.class,
            () -> new FeeAmount(
                FeeAmount.Mode.FIXED,
                new BigDecimal("10.001")
            )
        );
    }

    @Test
    void supportsZeroFee() {

        FeeAmount fee = new FeeAmount(
            FeeAmount.Mode.FIXED,
            BigDecimal.ZERO
        );

        assertEquals(
            new BigDecimal("0.00"),
            fee.calculate(new BigDecimal("5000"))
        );
    }
}
