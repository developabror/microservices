package com.example.demo;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController("/product")
public class ProductController {
    final ProductRepository productRepository;

    public ProductController(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @GetMapping("/{id}")
    @Cacheable(cacheNames = "product",key = "#id")
    public Product getProductById(@PathVariable Long id) {
        return productRepository.findById(id).orElseThrow();
    }
    @GetMapping
    @Cacheable(cacheNames = "product",key = "#root.methodName")
    public List<Product> getProducts() {
        return productRepository.findAll();
    }
    @PostMapping
    public Product createProduct(Product product) {
        return productRepository.save(product);
    }
}
