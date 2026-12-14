package com.tezza.lending.loan;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface LoanRepository
        extends JpaRepository<Loan, Long> {

    List<Loan> findByCustomer_IdOrderByIdDesc(
        Long customerId
    );

    @Query("""
        SELECT SUM(
            i.principalDue - i.principalPaid
        )
        FROM Loan l
        JOIN l.installments i
        WHERE l.customer.id = :customerId
        AND l.status IN :statuses
        """)
    BigDecimal sumOutstandingPrincipal(
        @Param("customerId") Long customerId,
        @Param("statuses") List<Loan.Status> statuses
    );

    default BigDecimal getCreditExposure(
            Long customerId
    ) {

        BigDecimal exposure = sumOutstandingPrincipal(
            customerId,
            List.of(
                Loan.Status.PENDING,
                Loan.Status.OPEN,
                Loan.Status.OVERDUE
            )
        );

        return exposure == null
            ? BigDecimal.ZERO.setScale(2)
            : exposure;
    }
}