package com.tezza.lending.customer;

import com.tezza.lending.common.DomainException;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Entity
@Table(name = "customers")
public class Customer {

    public enum Segment {
        RETAIL,
        BUSINESS
    }

    public enum Channel {
        SMS,
        EMAIL,
        PUSH
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "full_name", nullable = false, length = 150)
    private String fullName;

    @Column(name = "phone_number", nullable = false,
            unique = true, length = 20)
    private String phoneNumber;

    @Column(nullable = false, length = 150)
    private String email;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private Segment segment;

    @Column(name = "monthly_income", nullable = false,
            precision = 15, scale = 2)
    private BigDecimal monthlyIncome;

    @Column(name = "credit_limit", nullable = false,
            precision = 15, scale = 2)
    private BigDecimal creditLimit;

    @Column(name = "billing_day")
    private Integer billingDay;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "preferred_channel",
            nullable = false, length = 16)
    private Channel preferredChannel;

    @Column(name = "created_at",
            nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected Customer() {
    }

    public Customer(
            String fullName,
            String phoneNumber,
            String email,
            Segment segment,
            BigDecimal monthlyIncome,
            BigDecimal creditLimit,
            Integer billingDay,
            Channel preferredChannel,
            Clock clock
    ) {
        if (fullName == null || fullName.isBlank()
                || fullName.trim().length() > 150) {
            throw DomainException.invalid(
                "A valid customer name is required"
            );
        }

        if (phoneNumber == null ||
                !phoneNumber.matches("\\+[1-9]\\d{7,14}")) {
            throw DomainException.invalid(
                "Phone number must use international format"
            );
        }

        if (email == null || email.isBlank()
                || email.length() > 150) {
            throw DomainException.invalid(
                "A valid email address is required"
            );
        }

        if (segment == null || preferredChannel == null) {
            throw DomainException.invalid(
                "Customer segment and communication channel are required"
            );
        }

        if (billingDay != null &&
                (billingDay < 1 || billingDay > 28)) {
            throw DomainException.invalid(
                "Billing day must be between 1 and 28"
            );
        }

        validateMoney(monthlyIncome, "Monthly income");
        validateMoney(creditLimit, "Credit limit");

        this.fullName = fullName.trim();
        this.phoneNumber = phoneNumber;
        this.email = email.trim();
        this.segment = segment;
        this.monthlyIncome = monthlyIncome.setScale(2);
        this.creditLimit = creditLimit.setScale(2);
        this.billingDay = billingDay;
        this.preferredChannel = preferredChannel;

        this.createdAt = LocalDateTime.now(
            clock.withZone(ZoneOffset.UTC)
        );
    }

    private static void validateMoney(
            BigDecimal amount,
            String field
    ) {
        if (amount == null
                || amount.signum() < 0
                || amount.stripTrailingZeros().scale() > 2
                || amount.compareTo(
                    new BigDecimal("9999999999999.99")
                ) > 0) {
            throw DomainException.invalid(
                field + " must be a valid non-negative amount"
            );
        }
    }

    public void changeCreditLimit(
            BigDecimal newLimit,
            BigDecimal existingExposure
    ) {
        validateMoney(newLimit, "Credit limit");

        if (newLimit.compareTo(existingExposure) < 0) {
            throw DomainException.conflict(
                "Credit limit cannot be lower than existing exposure"
            );
        }

        this.creditLimit = newLimit.setScale(2);
    }

    public Long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getEmail() {
        return email;
    }

    public Segment getSegment() {
        return segment;
    }

    public BigDecimal getMonthlyIncome() {
        return monthlyIncome;
    }

    public BigDecimal getCreditLimit() {
        return creditLimit;
    }

    public Integer getBillingDay() {
        return billingDay;
    }

    public Channel getPreferredChannel() {
        return preferredChannel;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}