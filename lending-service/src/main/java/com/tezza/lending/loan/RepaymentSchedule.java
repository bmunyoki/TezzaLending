package com.tezza.lending.loan;

import com.tezza.lending.common.DomainException;
import com.tezza.lending.product.LoanProduct;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class RepaymentSchedule {

    private RepaymentSchedule() {
    }

    public record Entry(
        int number,
        LocalDate dueDate,
        BigDecimal principal,
        BigDecimal fee
    ) {
    }

    public static List<Entry> generate(
            LocalDate originationDate,
            int tenure,
            LoanProduct.TenureUnit tenureUnit,
            int installmentCount,
            Integer billingDay,
            BigDecimal principal,
            BigDecimal totalFee
    ) {

        if (originationDate == null || tenureUnit == null
                || tenure <= 0) {
            throw DomainException.invalid(
                "Invalid repayment schedule terms"
            );
        }

        if (installmentCount < 1
                || installmentCount > 120
                || installmentCount > tenure) {
            throw DomainException.invalid(
                "Installment count must be between 1 and "
                    + Math.min(tenure, 120)
            );
        }

        if (billingDay != null &&
                (billingDay < 1 || billingDay > 28)) {
            throw DomainException.invalid(
                "Invalid consolidated billing day"
            );
        }

        if (principal == null
                || principal.signum() <= 0
                || principal.stripTrailingZeros().scale() > 2
                || totalFee == null
                || totalFee.signum() < 0
                || totalFee.stripTrailingZeros().scale() > 2) {
            throw DomainException.invalid(
                "Invalid principal or fee amount"
            );
        }

        BigDecimal minimumPrincipal =
            BigDecimal.valueOf(installmentCount, 2);

        if (principal.compareTo(minimumPrincipal) < 0) {
            throw DomainException.invalid(
                "Principal is too small for the installment count"
            );
        }

        List<Entry> entries = new ArrayList<>();

        LocalDate previousDueDate = null;

        for (int i = 1; i <= installmentCount; i++) {

            long offset =
                ((long) tenure * i + installmentCount - 1)
                    / installmentCount;

            LocalDate dueDate = switch (tenureUnit) {

                case DAYS ->
                    originationDate.plusDays(offset);

                case MONTHS ->
                    originationDate.plusMonths(offset);
            };

            if (billingDay != null) {
                dueDate = alignToBillingDay(
                    dueDate,
                    billingDay
                );
            }

            if (dueDate.getYear() > 9999) {
                throw DomainException.invalid(
                    "Due date exceeds the supported date range"
                );
            }

            if (previousDueDate != null
                    && !dueDate.isAfter(previousDueDate)) {
                throw DomainException.invalid(
                    "Billing configuration produces duplicate "
                        + "installment dates; use fewer installments "
                        + "or individual billing"
                );
            }

            entries.add(
                new Entry(
                    i,
                    dueDate,
                    allocate(principal, installmentCount, i),
                    allocate(totalFee, installmentCount, i)
                )
            );

            previousDueDate = dueDate;
        }

        return List.copyOf(entries);
    }

    public static BigDecimal allocate(
            BigDecimal total,
            int count,
            int number
    ) {

        BigDecimal regularAmount = total.divide(
            BigDecimal.valueOf(count),
            2,
            RoundingMode.DOWN
        );

        if (number == count) {

            return total.subtract(
                regularAmount.multiply(
                    BigDecimal.valueOf(count - 1)
                )
            ).setScale(2);
        }

        return regularAmount;
    }

    private static LocalDate alignToBillingDay(
            LocalDate nominalDueDate,
            int billingDay
    ) {

        LocalDate billingDate =
            nominalDueDate.withDayOfMonth(billingDay);

        if (billingDate.isBefore(nominalDueDate)) {
            billingDate = billingDate.plusMonths(1);
        }

        return billingDate;
    }
}