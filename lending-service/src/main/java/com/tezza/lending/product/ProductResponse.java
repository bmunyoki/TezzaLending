package com.tezza.lending.product;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.ZoneOffset;

public record ProductResponse(

    Long id,
    String name,
    int minTenure,
    int maxTenure,
    LoanProduct.TenureUnit tenureUnit,
    boolean fixedTenure,

    FeeResponse serviceFee,
    LoanProduct.ServiceFeeTiming serviceFeeTiming,

    FeeResponse dailyFee,
    LoanProduct.DailyFeeCondition dailyFeeCondition,
    int dailyFeeAfterDueDays,

    FeeResponse lateFee,
    int lateFeeAfterDueDays,

    Instant createdAt

) {

    public record FeeResponse(
        FeeAmount.Mode mode,
        BigDecimal value
    ) {

        public static FeeResponse from(FeeAmount fee) {
            return new FeeResponse(
                fee.getMode(),
                fee.getValue()
            );
        }
    }

    public static ProductResponse from(LoanProduct product) {

        return new ProductResponse(
            product.getId(),
            product.getName(),
            product.getMinTenure(),
            product.getMaxTenure(),
            product.getTenureUnit(),
            product.isFixedTenure(),

            FeeResponse.from(product.getServiceFee()),
            product.getServiceFeeTiming(),

            FeeResponse.from(product.getDailyFee()),
            product.getDailyFeeCondition(),
            product.getDailyFeeAfterDueDays(),

            FeeResponse.from(product.getLateFee()),
            product.getLateFeeAfterDueDays(),

            product.getCreatedAt().toInstant(ZoneOffset.UTC)
        );
    }
}
