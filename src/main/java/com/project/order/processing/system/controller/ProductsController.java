package com.project.order.processing.system.controller;

import com.project.order.processing.system.entity.ProductsEntity;
import com.project.order.processing.system.service.ProductsService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
public class ProductsController {

    private final ProductsService productsService;

    public ProductsController(ProductsService productsService) {
        this.productsService = productsService;
    }

    @GetMapping("/products")
    public ResponseEntity<Page<ProductsEntity>> getAllProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(productsService.getAllProducts(page, size));
    }

    @GetMapping("/products/{id}")
    public ResponseEntity<ProductsEntity> getById(@PathVariable long id) {
        return ResponseEntity.ok(productsService.findById(id));
    }
}
