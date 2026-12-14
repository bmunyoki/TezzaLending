package com.tezza.lending.customer;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(
            CustomerService customerService
    ) {
        this.customerService = customerService;
    }

    @PostMapping
    public ResponseEntity<CustomerDtos.Response> create(
            @Valid @RequestBody
            CustomerDtos.CreateRequest request
    ) {

        CustomerDtos.Response customer =
            customerService.create(request);

        URI location = URI.create(
            "/api/v1/customers/" + customer.id()
        );

        return ResponseEntity
            .created(location)
            .body(customer);
    }

    @GetMapping
    public List<CustomerDtos.Response> findAll() {
        return customerService.findAll();
    }

    @GetMapping("/{id}")
    public CustomerDtos.Response findById(
            @PathVariable Long id
    ) {
        return customerService.findById(id);
    }

    @PatchMapping("/{id}/credit-limit")
    public CustomerDtos.Response changeCreditLimit(
            @PathVariable Long id,
            @Valid @RequestBody
            CustomerDtos.CreditLimitRequest request
    ) {

        return customerService.changeCreditLimit(
            id,
            request
        );
    }
}