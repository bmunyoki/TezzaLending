package com.tezza.lending.loan;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "loan_installments")
public class LoanInstallment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "loan_id", nullable = false)
    private Loan loan;

    @Column(name = "installment_number", nullable = false)
    private int installmentNumber;

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @Column(name = "principal_due", nullable = false,
            precision = 15, scale = 2)
    private BigDecimal principalDue;

    @Column(name = "principal_paid", nullable = false,
            precision = 15, scale = 2)
    private BigDecimal principalPaid;

    @Column(name = "fee_due", nullable = false,
            precision = 15, scale = 2)
    private BigDecimal feeDue;

    @Column(name = "fee_paid", nullable = false,
            precision = 15, scale = 2)
    private BigDecimal feePaid;

    protected LoanInstallment() {
    }

    LoanInstallment(
            Loan loan,
            RepaymentSchedule.Entry entry
    ) {

        this.loan = loan;
        this.installmentNumber = entry.number();
        this.dueDate = entry.dueDate();

        this.principalDue = entry.principal();
        this.principalPaid = BigDecimal.ZERO.setScale(2);

        this.feeDue = entry.fee();
        this.feePaid = BigDecimal.ZERO.setScale(2);
    }

    public BigDecimal getOutstandingPrincipal() {
        return principalDue.subtract(principalPaid);
    }

    public BigDecimal getOutstandingFee() {
        return feeDue.subtract(feePaid);
    }

    public BigDecimal getOutstandingAmount() {
        return getOutstandingPrincipal()
            .add(getOutstandingFee());
    }

    public boolean isPaid() {
        return getOutstandingAmount().signum() == 0;
    }

    public boolean isOverdue(LocalDate date) {
        return dueDate.isBefore(date) && !isPaid();
    }

    public Long getId() {
        return id;
    }

    public int getInstallmentNumber() {
        return installmentNumber;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public BigDecimal getPrincipalDue() {
        return principalDue;
    }

    public BigDecimal getPrincipalPaid() {
        return principalPaid;
    }

    public BigDecimal getFeeDue() {
        return feeDue;
    }

    public BigDecimal getFeePaid() {
        return feePaid;
    }
}