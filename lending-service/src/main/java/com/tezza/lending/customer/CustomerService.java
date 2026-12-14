package com.tezza.lending.customer;

import com.tezza.lending.common.DomainException;
import com.tezza.lending.loan.LoanRepository;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final LoanRepository loanRepository;
    private final Clock clock;

    public CustomerService(
            CustomerRepository customerRepository,
            LoanRepository loanRepository,
            Clock clock
    ) {
        this.customerRepository = customerRepository;
        this.loanRepository = loanRepository;
        this.clock = clock;
    }

    @Transactional
    public CustomerDtos.Response create(
            CustomerDtos.CreateRequest request
    ) {

        if (customerRepository.existsByPhoneNumber(
                request.phoneNumber()
        )) {
            throw DomainException.conflict(
                "A customer with this phone number already exists"
            );
        }

        Customer customer = new Customer(
            request.fullName(),
            request.phoneNumber(),
            request.email(),
            request.segment(),
            request.monthlyIncome(),
            request.creditLimit(),
            request.billingDay(),
            request.preferredChannel(),
            clock
        );

        Customer saved =
            customerRepository.saveAndFlush(customer);

        return CustomerDtos.Response.from(
            saved,
            BigDecimal.ZERO.setScale(2)
        );
    }

    public CustomerDtos.Response findById(Long id) {

        Customer customer = getCustomer(id);

        return toResponse(customer);
    }

    public List<CustomerDtos.Response> findAll() {

        return customerRepository
            .findAll(Sort.by(Sort.Direction.DESC, "id"))
            .stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional
    public CustomerDtos.Response changeCreditLimit(
            Long id,
            CustomerDtos.CreditLimitRequest request
    ) {

        Customer customer = customerRepository
            .findByIdForUpdate(id)
            .orElseThrow(() ->
                DomainException.notFound(
                    "Customer not found: " + id
                )
            );

        BigDecimal exposure =
            loanRepository.getCreditExposure(id);

        customer.changeCreditLimit(
            request.creditLimit(),
            exposure
        );

        return CustomerDtos.Response.from(
            customer,
            exposure
        );
    }

    private Customer getCustomer(Long id) {

        return customerRepository.findById(id)
            .orElseThrow(() ->
                DomainException.notFound(
                    "Customer not found: " + id
                )
            );
    }

    private CustomerDtos.Response toResponse(
            Customer customer
    ) {

        BigDecimal exposure =
            loanRepository.getCreditExposure(
                customer.getId()
            );

        return CustomerDtos.Response.from(
            customer,
            exposure
        );
    }
}