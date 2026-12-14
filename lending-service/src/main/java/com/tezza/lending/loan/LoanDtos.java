package com.tezza.lending.loan;

import com.tezza.lending.product.LoanProduct;
import com.tezza.lending.product.ProductResponse;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public final class LoanDtos {

    private LoanDtos() {
    }

    public record CreateRequest(

        @NotNull
        @Positive
        Long customerId,

        @NotNull
        @Positive
        Long productId,

        @NotNull
        @DecimalMin("0.01")
        @Digits(integer = 13, fraction = 2)
        BigDecimal principal,

        @NotNull
        @Positive
        Integer tenure,

        @NotNull
        Loan.Structure structure,

        @NotNull
        Loan.BillingCycle billingCycle,

        @NotNull
        @Min(1)
        @Max(120)
        Integer installmentCount

    ) {
    }

    public record TermsResponse(

        LoanProduct.TenureUnit tenureUnit,

        ProductResponse.FeeResponse serviceFee,
        LoanProduct.ServiceFeeTiming serviceFeeTiming,

        ProductResponse.FeeResponse dailyFee,
        LoanProduct.DailyFeeCondition dailyFeeCondition,
        int dailyFeeAfterDueDays,

        ProductResponse.FeeResponse lateFee,
        int lateFeeAfterDueDays

    ) {

        public static TermsResponse from(LoanTerms terms) {

            return new TermsResponse(
                terms.getTenureUnit(),

                ProductResponse.FeeResponse.from(
                    terms.getServiceFee()
                ),
                terms.getServiceFeeTiming(),

                ProductResponse.FeeResponse.from(
                    terms.getDailyFee()
                ),
                terms.getDailyFeeCondition(),
                terms.getDailyFeeAfterDueDays(),

                ProductResponse.FeeResponse.from(
                    terms.getLateFee()
                ),
                terms.getLateFeeAfterDueDays()
            );
        }
    }

    public record InstallmentResponse(

        Long id,
        int number,
        LocalDate dueDate,

        BigDecimal principalDue,
        BigDecimal principalPaid,

        BigDecimal feeDue,
        BigDecimal feePaid,

        BigDecimal outstandingAmount,
        boolean paid

    ) {

        public static InstallmentResponse from(
                LoanInstallment installment
        ) {

            return new InstallmentResponse(
                installment.getId(),
                installment.getInstallmentNumber(),
                installment.getDueDate(),

                installment.getPrincipalDue(),
                installment.getPrincipalPaid(),

                installment.getFeeDue(),
                installment.getFeePaid(),

                installment.getOutstandingAmount(),
                installment.isPaid()
            );
        }
    }

    public record Response(

        Long id,

        Long customerId,
        Long productId,
        String productName,

        BigDecimal principal,
        int tenure,

        Loan.Structure structure,
        Loan.BillingCycle billingCycle,
        Integer billingDay,
        Loan.Status status,

        LocalDate originationDate,
        LocalDate maturityDate,

        BigDecimal expectedServiceFee,
        BigDecimal outstandingPrincipal,
        BigDecimal outstandingFees,
        BigDecimal outstandingBalance,

        TermsResponse terms,

        List<InstallmentResponse> installments

    ) {

        public static Response from(Loan loan) {

            return new Response(
                loan.getId(),

                loan.getCustomer().getId(),
                loan.getProduct().getId(),
                loan.getProduct().getName(),

                loan.getPrincipal(),
                loan.getTenure(),

                loan.getStructure(),
                loan.getBillingCycle(),
                loan.getBillingDay(),
                loan.getStatus(),

                loan.getOriginationDate(),
                loan.getMaturityDate(),

                loan.getExpectedServiceFee(),
                loan.getOutstandingPrincipal(),
                loan.getOutstandingFees(),
                loan.getOutstandingBalance(),

                TermsResponse.from(loan.getTerms()),

                loan.getInstallments().stream()
                    .map(InstallmentResponse::from)
                    .toList()
            );
        }
    }
}