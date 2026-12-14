package com.tezza.lending.loan;

import com.tezza.lending.common.DomainException;
import com.tezza.lending.customer.Customer;
import com.tezza.lending.customer.CustomerRepository;
import com.tezza.lending.product.LoanProduct;
import com.tezza.lending.product.ProductService;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class LoanService {

    private final LoanRepository loanRepository;
    private final CustomerRepository customerRepository;
    private final ProductService productService;
    private final Clock clock;

    public LoanService(
            LoanRepository loanRepository,
            CustomerRepository customerRepository,
            ProductService productService,
            Clock clock
    ) {
        this.loanRepository = loanRepository;
        this.customerRepository = customerRepository;
        this.productService = productService;
        this.clock = clock;
    }

    @Transactional
    public LoanDtos.Response create(
            LoanDtos.CreateRequest request
    ) {

        Customer customer = customerRepository
            .findByIdForUpdate(request.customerId())
            .orElseThrow(() ->
                DomainException.notFound(
                    "Customer not found: "
                        + request.customerId()
                )
            );

        LoanProduct product =
            productService.getProduct(request.productId());

        Loan loan = new Loan(
            customer,
            product,
            request.principal(),
            request.tenure(),
            request.structure(),
            request.billingCycle(),
            request.installmentCount(),
            clock
        );

        BigDecimal exposure =
            loanRepository.getCreditExposure(
                customer.getId()
            );

        BigDecimal availableCredit =
            customer.getCreditLimit().subtract(exposure);

        if (loan.getPrincipal()
                .compareTo(availableCredit) > 0) {

            throw DomainException.conflict(
                "Insufficient available credit. Available: "
                    + availableCredit.max(BigDecimal.ZERO)
                        .setScale(2)
            );
        }

        Loan savedLoan =
            loanRepository.saveAndFlush(loan);

        return LoanDtos.Response.from(savedLoan);
    }

    public LoanDtos.Response findById(Long id) {

        Loan loan = loanRepository.findById(id)
            .orElseThrow(() ->
                DomainException.notFound(
                    "Loan not found: " + id
                )
            );

        return LoanDtos.Response.from(loan);
    }

    public List<LoanDtos.Response> findAll(
            Long customerId
    ) {

        List<Loan> loans;

        if (customerId == null) {

            loans = loanRepository.findAll(
                Sort.by(Sort.Direction.DESC, "id")
            );

        } else {

            if (!customerRepository.existsById(customerId)) {
                throw DomainException.notFound(
                    "Customer not found: " + customerId
                );
            }

            loans = loanRepository
                .findByCustomer_IdOrderByIdDesc(customerId);
        }

        return loans.stream()
            .map(LoanDtos.Response::from)
            .toList();
    }
}