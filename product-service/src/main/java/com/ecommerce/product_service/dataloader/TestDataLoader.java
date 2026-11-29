package com.ecommerce.product_service.dataloader;

import com.ecommerce.product_service.model.Product;
import com.ecommerce.product_service.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class TestDataLoader implements CommandLineRunner {

    private final ProductRepository repository;

    @Override
    public void run(String @NonNull ... args) throws Exception {
        Product product = Product.builder()
                .name("Samsung Galaxy S24")
                .description("Smartphone with AI")
                .price(BigDecimal.valueOf(1200))
                .build();

        repository.save(product);

        System.out.println("Test data loaded successfully.");
    }
}
