package com.tezza.lending.product;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<LoanProduct, Long> {

    boolean existsByNameIgnoreCase(String name);
}
