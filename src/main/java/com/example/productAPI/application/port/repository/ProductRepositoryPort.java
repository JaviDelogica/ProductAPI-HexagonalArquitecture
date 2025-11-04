package com.example.productAPI.application.port.repository;

import com.example.productAPI.domain.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface ProductRepositoryPort {
	Product createProduct(Product product);
	Page<Product> findAll(Pageable pageable);
	Page<Product> findByFilters(String email, Boolean active, Pageable pageable);
	Optional<Product> findProductById(Long id);
	Optional<Product> findProductBySku(String sku);
	Product updateProduct(Product product);
	void deleteProduct(Product product);
}
