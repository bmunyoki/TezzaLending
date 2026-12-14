package com.tezza.lending.loan;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/loans")
public class LoanController {

    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    @PostMapping
    public ResponseEntity<LoanDtos.Response> create(
            @Valid @RequestBody
            LoanDtos.CreateRequest request
    ) {

        LoanDtos.Response loan =
            loanService.create(request);

        URI location = URI.create(
            "/api/v1/loans/" + loan.id()
        );

        return ResponseEntity
            .created(location)
            .body(loan);
    }

    @GetMapping
    public List<LoanDtos.Response> findAll(
            @RequestParam(required = false)
            Long customerId
    ) {

        return loanService.findAll(customerId);
    }

    @GetMapping("/{id}")
    public LoanDtos.Response findById(
            @PathVariable Long id
    ) {

        return loanService.findById(id);
    }
}