package com.shoplite.controller;

import com.shoplite.domain.Product;
import com.shoplite.repo.ProductRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class CatalogController {
    private final ProductRepository repo;

    public CatalogController(ProductRepository repo) { this.repo = repo; }

    @GetMapping("/catalog")
    public List<Product> list() {
        return repo.findAll();
    }
}