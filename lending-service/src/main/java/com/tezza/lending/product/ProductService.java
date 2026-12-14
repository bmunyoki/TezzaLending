package com.tezza.lending.product;

import com.tezza.lending.common.DomainException;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(
            ProductRepository productRepository
    ) {
        this.productRepository = productRepository;
    }

    @Transactional
    public ProductResponse create(ProductRequest request) {

        String name = request.name().trim();

        if (productRepository.existsByNameIgnoreCase(name)) {
            throw DomainException.conflict(
                "A product with this name already exists"
            );
        }

        LoanProduct product = new LoanProduct(
            name,
            request.minTenure(),
            request.maxTenure(),
            request.tenureUnit(),

            request.serviceFee().toDomain(),
            request.serviceFeeTiming(),

            request.dailyFee().toDomain(),
            request.dailyFeeCondition(),
            request.dailyFeeAfterDueDays(),

            request.lateFee().toDomain(),
            request.lateFeeAfterDueDays()
        );

        LoanProduct savedProduct =
            productRepository.saveAndFlush(product);

        return ProductResponse.from(savedProduct);
    }

    public ProductResponse findById(Long id) {
        return ProductResponse.from(getProduct(id));
    }

    public List<ProductResponse> findAll() {

        return productRepository
            .findAll(Sort.by(Sort.Direction.DESC, "id"))
            .stream()
            .map(ProductResponse::from)
            .toList();
    }

    public LoanProduct getProduct(Long id) {

        return productRepository.findById(id)
            .orElseThrow(() ->
                DomainException.notFound(
                    "Loan product not found: " + id
                )
            );
    }
}
