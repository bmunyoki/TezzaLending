package com.tezza.lending.loan;

import com.tezza.lending.common.DomainException;
import com.tezza.lending.customer.Customer;
import com.tezza.lending.product.FeeAmount;
import com.tezza.lending.product.LoanProduct;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.*;

class LoanTest {

    private final Clock clock = Clock.fixed(
        Instant.parse("2026-12-14T08:00:00Z"),
        ZoneId.of("Africa/Nairobi")
    );

    private Customer customer() {

        return new Customer(
            "Test Customer",
            "+254700000001",
            "customer@example.com",
            Customer.Segment.RETAIL,
            new BigDecimal("80000.00"),
            new BigDecimal("50000.00"),
            5,
            Customer.Channel.SMS,
            clock
        );
    }

    private LoanProduct product(
            LoanProduct.ServiceFeeTiming timing
    ) {

        return new LoanProduct(
            "Test Loan",
            30,
            30,
            LoanProduct.TenureUnit.DAYS,

            new FeeAmount(
                FeeAmount.Mode.PERCENTAGE,
                new BigDecimal("3.5")
            ),
            timing,

            new FeeAmount(
                FeeAmount.Mode.FIXED,
                new BigDecimal("10")
            ),
            LoanProduct.DailyFeeCondition.OVERDUE,
            2,

            new FeeAmount(
                FeeAmount.Mode.FIXED,
                new BigDecimal("250")
            ),
            5
        );
    }

    @Test
    void appliesOriginationServiceFee() {

        LoanProduct product = product(
            LoanProduct.ServiceFeeTiming.ORIGINATION
        );

        Loan loan = new Loan(
            customer(),
            product,
            new BigDecimal("10000.00"),
            30,
            Loan.Structure.LUMP_SUM,
            Loan.BillingCycle.INDIVIDUAL,
            1,
            clock
        );

        assertEquals(
            Loan.Status.PENDING,
            loan.getStatus()
        );

        assertEquals(
            new BigDecimal("10350.00"),
            loan.getOutstandingBalance()
        );

        assertNotSame(
            product.getServiceFee(),
            loan.getTerms().getServiceFee()
        );
    }

    @Test
    void defersDisbursementServiceFee() {

        Loan loan = new Loan(
            customer(),
            product(
                LoanProduct.ServiceFeeTiming.DISBURSEMENT
            ),
            new BigDecimal("10000.00"),
            30,
            Loan.Structure.LUMP_SUM,
            Loan.BillingCycle.INDIVIDUAL,
            1,
            clock
        );

        assertEquals(
            new BigDecimal("10000.00"),
            loan.getOutstandingBalance()
        );

        assertEquals(
            new BigDecimal("350.00"),
            loan.getExpectedServiceFee()
        );

        assertEquals(
            new BigDecimal("0.00"),
            loan.getOutstandingFees()
        );
    }

    @Test
    void rejectsLumpSumWithMultipleInstallments() {

        assertThrows(
            DomainException.class,
            () -> new Loan(
                customer(),
                product(
                    LoanProduct.ServiceFeeTiming.ORIGINATION
                ),
                new BigDecimal("10000.00"),
                30,
                Loan.Structure.LUMP_SUM,
                Loan.BillingCycle.INDIVIDUAL,
                3,
                clock
            )
        );
    }
}