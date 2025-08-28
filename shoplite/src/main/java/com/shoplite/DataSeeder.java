package com.shoplite;

import com.shoplite.domain.Product;
import com.shoplite.repo.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedProducts(ProductRepository repo) {
        return args -> {
            if (repo.count() == 0) {
                repo.save(new Product("Coffee Beans", 14.99));
                repo.save(new Product("Green Tea", 9.49));
                repo.save(new Product("Espresso Cleaner", 6.25));
            }
        };
    }
}