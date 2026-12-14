package com.tezza.lending.loan;

import com.tezza.lending.common.DomainException;
import com.tezza.lending.product.LoanProduct.TenureUnit;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RepaymentScheduleTest {

    private final LocalDate originationDate =
        LocalDate.of(2026, 12, 14);

    @Test
    void generatesLumpSumSchedule() {

        var schedule = RepaymentSchedule.generate(
            originationDate,
            30,
            TenureUnit.DAYS,
            1,
            null,
            new BigDecimal("10000.00"),
            new BigDecimal("350.00")
        );

        assertEquals(1, schedule.size());

        var installment = schedule.getFirst();

        assertEquals(
            LocalDate.of(2027, 1, 13),
            installment.dueDate()
        );

        assertEquals(
            new BigDecimal("10000.00"),
            installment.principal()
        );

        assertEquals(
            new BigDecimal("350.00"),
            installment.fee()
        );
    }

    @Test
    void preservesPrincipalAndFeeTotalsAfterRounding() {

        var schedule = RepaymentSchedule.generate(
            originationDate,
            30,
            TenureUnit.DAYS,
            3,
            null,
            new BigDecimal("1000.00"),
            new BigDecimal("100.00")
        );

        BigDecimal totalPrincipal = schedule.stream()
            .map(RepaymentSchedule.Entry::principal)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalFee = schedule.stream()
            .map(RepaymentSchedule.Entry::fee)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        assertEquals(
            new BigDecimal("1000.00"),
            totalPrincipal
        );

        assertEquals(
            new BigDecimal("100.00"),
            totalFee
        );

        assertEquals(
            new BigDecimal("333.33"),
            schedule.getFirst().principal()
        );

        assertEquals(
            new BigDecimal("333.34"),
            schedule.getLast().principal()
        );
    }

    @Test
    void generatesMonthlyScheduleAcrossShortMonths() {

        var schedule = RepaymentSchedule.generate(
            LocalDate.of(2027, 1, 31),
            3,
            TenureUnit.MONTHS,
            3,
            null,
            new BigDecimal("30000.00"),
            BigDecimal.ZERO
        );

        List<LocalDate> dueDates = schedule.stream()
            .map(RepaymentSchedule.Entry::dueDate)
            .toList();

        assertEquals(
            List.of(
                LocalDate.of(2027, 2, 28),
                LocalDate.of(2027, 3, 31),
                LocalDate.of(2027, 4, 30)
            ),
            dueDates
        );
    }

    @Test
    void movesDueDateToNextConsolidatedBillingDay() {

        var schedule = RepaymentSchedule.generate(
            originationDate,
            30,
            TenureUnit.DAYS,
            1,
            5,
            new BigDecimal("10000.00"),
            BigDecimal.ZERO
        );

        assertEquals(
            LocalDate.of(2027, 2, 5),
            schedule.getFirst().dueDate()
        );
    }

    @Test
    void preservesDateAlreadyOnBillingDay() {

        var schedule = RepaymentSchedule.generate(
            LocalDate.of(2026, 12, 5),
            1,
            TenureUnit.MONTHS,
            1,
            5,
            new BigDecimal("10000.00"),
            BigDecimal.ZERO
        );

        assertEquals(
            LocalDate.of(2027, 1, 5),
            schedule.getFirst().dueDate()
        );
    }

    @Test
    void rejectsDuplicateConsolidatedInstallmentDates() {

        assertThrows(
            DomainException.class,
            () -> RepaymentSchedule.generate(
                originationDate,
                30,
                TenureUnit.DAYS,
                3,
                5,
                new BigDecimal("10000.00"),
                BigDecimal.ZERO
            )
        );
    }

    @Test
    void rejectsInstallmentCountExceedingTenure() {

        assertThrows(
            DomainException.class,
            () -> RepaymentSchedule.generate(
                originationDate,
                3,
                TenureUnit.MONTHS,
                6,
                null,
                new BigDecimal("10000.00"),
                BigDecimal.ZERO
            )
        );
    }

    @Test
    void rejectsPrincipalTooSmallForInstallmentCount() {

        assertThrows(
            DomainException.class,
            () -> RepaymentSchedule.generate(
                originationDate,
                30,
                TenureUnit.DAYS,
                3,
                null,
                new BigDecimal("0.02"),
                BigDecimal.ZERO
            )
        );
    }
}