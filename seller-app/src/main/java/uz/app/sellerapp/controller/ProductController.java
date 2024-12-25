package uz.app.sellerapp.controller;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import uz.app.sellerapp.entity.Product;
import uz.app.sellerapp.payload.ProductDTO;
import uz.app.sellerapp.repository.ProductRepository;

import java.util.List;

@RestController
@RequestMapping("/seller/product")
public class ProductController {

    final ProductRepository productRepository;

//    HashMap<Long, Product> products = new HashMap<Long, Product>();

    public ProductController(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }



    @GetMapping
    public ResponseEntity<?> getProducts() {
        List<Product> all = productRepository.findAll();
        return ResponseEntity.ok(all);
    }

    @GetMapping("/{id}")

    public ResponseEntity<?> getProduct(@PathVariable Long id) {
        return ResponseEntity.ok(getProductFromCache(id));
    }

    @PostMapping
    public ResponseEntity<?> addProduct(@RequestBody ProductDTO productDTO) {
        Product product = new Product();
        product.setName(productDTO.getName());
        product.setDescription(productDTO.getDescription());
        product.setPrice(productDTO.getPrice());
        productRepository.save(product);
        return ResponseEntity.ok("Product added successfully");
    }

    @PutMapping("/{id}")
    @CacheEvict(cacheNames = "product", key = "#id")
    public ResponseEntity<?> updateProduct(@PathVariable Long id, @RequestBody ProductDTO productDTO) {
        Product product = productRepository.findById(id).orElseThrow();
        product.setName(productDTO.getName());
        product.setDescription(productDTO.getDescription());
        product.setPrice(productDTO.getPrice());
        productRepository.save(product);
        return ResponseEntity.ok("Product updated successfully");
    }


    @Cacheable(value = "product", key = "#id")
    public Product getProductFromCache(Long id){
        return productRepository.findById(id).orElseThrow();
    }




}
