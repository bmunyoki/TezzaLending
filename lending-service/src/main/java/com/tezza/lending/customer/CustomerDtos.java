package com.tezza.lending.customer;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.ZoneOffset;

public final class CustomerDtos {

    private CustomerDtos() {
    }

    public record CreateRequest(

        @NotBlank
        @Size(max = 150)
        String fullName,

        @NotBlank
        @Pattern(regexp = "\\+[1-9]\\d{7,14}")
        String phoneNumber,

        @NotBlank
        @Email
        @Size(max = 150)
        String email,

        @NotNull
        Customer.Segment segment,

        @NotNull
        @DecimalMin("0.00")
        @Digits(integer = 13, fraction = 2)
        BigDecimal monthlyIncome,

        @NotNull
        @DecimalMin("0.00")
        @Digits(integer = 13, fraction = 2)
        BigDecimal creditLimit,

        @Min(1)
        @Max(28)
        Integer billingDay,

        @NotNull
        Customer.Channel preferredChannel

    ) {
    }

    public record CreditLimitRequest(

        @NotNull
        @DecimalMin("0.00")
        @Digits(integer = 13, fraction = 2)
        BigDecimal creditLimit

    ) {
    }

    public record Response(

        Long id,
        String fullName,
        String phoneNumber,
        String email,
        Customer.Segment segment,

        BigDecimal monthlyIncome,
        BigDecimal creditLimit,
        BigDecimal usedCredit,
        BigDecimal availableCredit,

        Integer billingDay,
        Customer.Channel preferredChannel,

        Instant createdAt

    ) {

        public static Response from(
                Customer customer,
                BigDecimal exposure
        ) {

            BigDecimal available = customer.getCreditLimit()
                .subtract(exposure)
                .max(BigDecimal.ZERO)
                .setScale(2);

            return new Response(
                customer.getId(),
                customer.getFullName(),
                customer.getPhoneNumber(),
                customer.getEmail(),
                customer.getSegment(),

                customer.getMonthlyIncome(),
                customer.getCreditLimit(),
                exposure.setScale(2),
                available,

                customer.getBillingDay(),
                customer.getPreferredChannel(),

                customer.getCreatedAt()
                    .toInstant(ZoneOffset.UTC)
            );
        }
    }
}