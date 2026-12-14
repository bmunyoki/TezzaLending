package com.tezza.lending.product;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ProductRequest(

    @NotBlank
    @Size(max = 120)
    String name,

    @NotNull
    @Positive
    Integer minTenure,

    @NotNull
    @Positive
    Integer maxTenure,

    @NotNull
    LoanProduct.TenureUnit tenureUnit,

    @NotNull
    @Valid
    FeeInput serviceFee,

    @NotNull
    LoanProduct.ServiceFeeTiming serviceFeeTiming,

    @NotNull
    @Valid
    FeeInput dailyFee,

    @NotNull
    LoanProduct.DailyFeeCondition dailyFeeCondition,

    @NotNull
    @PositiveOrZero
    Integer dailyFeeAfterDueDays,

    @NotNull
    @Valid
    FeeInput lateFee,

    @NotNull
    @PositiveOrZero
    Integer lateFeeAfterDueDays

) {

    public record FeeInput(

        @NotNull
        FeeAmount.Mode mode,

        @NotNull
        @DecimalMin("0.0")
        @Digits(integer = 11, fraction = 4)
        BigDecimal value

    ) {

        public FeeAmount toDomain() {
            return new FeeAmount(mode, value);
        }
    }
}
