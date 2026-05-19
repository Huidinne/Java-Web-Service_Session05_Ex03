package org.example.ex_03.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.ex_03.model.Product;
import org.example.ex_03.repository.ProductRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductRepository productRepository;

    // GET tất cả
    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts() {
        return ResponseEntity.ok(
                productRepository.findAll()
        );
    }

    // GET theo ID
    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(
            @PathVariable Long id
    ) {
        return productRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(
                        ResponseEntity.notFound().build()
                );
    }

    // POST
    @PostMapping
    public ResponseEntity<Product> createProduct(
            @Valid @RequestBody Product product
    ) {

        Product saved =
                productRepository.save(product);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(saved);
    }

    // PUT - cập nhật toàn bộ
    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody Product product
    ) {

        return productRepository.findById(id)
                .map(existingProduct -> {

                    existingProduct.setName(
                            product.getName()
                    );

                    existingProduct.setPrice(
                            product.getPrice()
                    );

                    Product updated =
                            productRepository.save(
                                    existingProduct
                            );

                    return ResponseEntity.ok(updated);

                })
                .orElse(
                        ResponseEntity.notFound().build()
                );
    }

    // PATCH - cập nhật một phần
    @PatchMapping("/{id}")
    public ResponseEntity<Product> patchProduct(
            @PathVariable Long id,
            @RequestBody Map<String,Object> updates
    ) {

        return productRepository.findById(id)
                .map(product -> {

                    if(updates.containsKey("name")){
                        product.setName(
                                updates.get("name").toString()
                        );
                    }

                    if(updates.containsKey("price")){

                        product.setPrice(
                                Double.parseDouble(
                                        updates.get("price").toString()
                                )
                        );
                    }

                    Product updated =
                            productRepository.save(product);

                    return ResponseEntity.ok(updated);

                })
                .orElse(
                        ResponseEntity.notFound().build()
                );
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(
            @PathVariable Long id
    ) {

        return productRepository.findById(id)
                .map(product -> {

                    productRepository.delete(product);

                    return ResponseEntity
                            .noContent()
                            .<Void>build();

                })
                .orElse(
                        ResponseEntity.notFound().build()
                );
    }

}