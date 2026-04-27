package com.project.order.processing.system.service;


import com.project.order.processing.system.entity.ProductsEntity;
import com.project.order.processing.system.repository.ProductsRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
public class ProductsService {
    private final ProductsRepository productsRepository;

    public ProductsService(ProductsRepository productsRepository) {
        this.productsRepository = productsRepository;
    }

    public ProductsEntity findById(Long id) {
        return productsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
    }

    public Page<ProductsEntity> getAllProducts(int page,int size) {
        return productsRepository.findAll(PageRequest.of(page, size));
    }
}
