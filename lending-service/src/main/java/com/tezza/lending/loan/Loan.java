package com.tezza.lending.loan;

import com.tezza.lending.common.DomainException;
import com.tezza.lending.customer.Customer;
import com.tezza.lending.product.LoanProduct;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "loans")
public class Loan {

    public enum Status {
        PENDING,
        OPEN,
        OVERDUE,
        CLOSED,
        CANCELLED,
        WRITTEN_OFF
    }

    public enum Structure {
        LUMP_SUM,
        INSTALLMENTS
    }

    public enum BillingCycle {
        INDIVIDUAL,
        CONSOLIDATED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private LoanProduct product;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal principal;

    @Column(nullable = false)
    private int tenure;

    @Embedded
    private LoanTerms terms;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 16)
    private Structure structure;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "billing_cycle",
            nullable = false, length = 16)
    private BillingCycle billingCycle;

    @Column(name = "billing_day")
    private Integer billingDay;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private Status status;

    @Column(name = "origination_date", nullable = false)
    private LocalDate originationDate;

    @Column(name = "created_at",
            nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @OneToMany(
        mappedBy = "loan",
        cascade = CascadeType.ALL,
        orphanRemoval = true
    )
    @OrderBy("installmentNumber ASC")
    private List<LoanInstallment> installments =
        new ArrayList<>();

    protected Loan() {
    }

    public Loan(
            Customer customer,
            LoanProduct product,
            BigDecimal principal,
            int tenure,
            Structure structure,
            BillingCycle billingCycle,
            int installmentCount,
            Clock clock
    ) {

        if (customer == null || product == null
                || structure == null || billingCycle == null) {
            throw DomainException.invalid(
                "Loan configuration is incomplete"
            );
        }

        if (principal == null
                || principal.signum() <= 0
                || principal.stripTrailingZeros().scale() > 2
                || principal.compareTo(
                    new BigDecimal("9999999999999.99")
                ) > 0) {
            throw DomainException.invalid(
                "A valid positive loan principal is required"
            );
        }

        product.validateTenure(tenure);

        if (structure == Structure.LUMP_SUM
                && installmentCount != 1) {
            throw DomainException.invalid(
                "A lump-sum loan must have exactly one installment"
            );
        }

        if (structure == Structure.INSTALLMENTS
                && installmentCount < 2) {
            throw DomainException.invalid(
                "An installment loan requires at least two installments"
            );
        }

        if (billingCycle == BillingCycle.CONSOLIDATED
                && customer.getBillingDay() == null) {
            throw DomainException.invalid(
                "Customer has no consolidated billing day configured"
            );
        }

        this.customer = customer;
        this.product = product;
        this.principal = principal.setScale(2);
        this.tenure = tenure;
        this.structure = structure;
        this.billingCycle = billingCycle;

        this.billingDay =
            billingCycle == BillingCycle.CONSOLIDATED
                ? customer.getBillingDay()
                : null;

        this.terms = new LoanTerms(product);

        this.status = Status.PENDING;

        this.originationDate = LocalDate.now(clock);

        this.createdAt = LocalDateTime.now(
            clock.withZone(ZoneOffset.UTC)
        );

        BigDecimal originationFee =
            terms.getServiceFeeTiming()
                == LoanProduct.ServiceFeeTiming.ORIGINATION

                ? terms.getServiceFee().calculate(principal)

                : BigDecimal.ZERO.setScale(2);

        List<RepaymentSchedule.Entry> schedule =
            RepaymentSchedule.generate(
                originationDate,
                tenure,
                terms.getTenureUnit(),
                installmentCount,
                billingDay,
                this.principal,
                originationFee
            );

        for (RepaymentSchedule.Entry entry : schedule) {
            installments.add(
                new LoanInstallment(this, entry)
            );
        }
    }

    public BigDecimal getOutstandingPrincipal() {

        return installments.stream()
            .map(LoanInstallment::getOutstandingPrincipal)
            .reduce(
                BigDecimal.ZERO.setScale(2),
                BigDecimal::add
            );
    }

    public BigDecimal getOutstandingFees() {

        return installments.stream()
            .map(LoanInstallment::getOutstandingFee)
            .reduce(
                BigDecimal.ZERO.setScale(2),
                BigDecimal::add
            );
    }

    public BigDecimal getOutstandingBalance() {

        return getOutstandingPrincipal()
            .add(getOutstandingFees());
    }

    public BigDecimal getExpectedServiceFee() {
        return terms.getServiceFee().calculate(principal);
    }

    public LocalDate getMaturityDate() {

        return installments.stream()
            .map(LoanInstallment::getDueDate)
            .max(LocalDate::compareTo)
            .orElseThrow();
    }

    public Long getId() {
        return id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public LoanProduct getProduct() {
        return product;
    }

    public BigDecimal getPrincipal() {
        return principal;
    }

    public int getTenure() {
        return tenure;
    }

    public LoanTerms getTerms() {
        return terms;
    }

    public Structure getStructure() {
        return structure;
    }

    public BillingCycle getBillingCycle() {
        return billingCycle;
    }

    public Integer getBillingDay() {
        return billingDay;
    }

    public Status getStatus() {
        return status;
    }

    public LocalDate getOriginationDate() {
        return originationDate;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public List<LoanInstallment> getInstallments() {
        return List.copyOf(installments);
    }
}