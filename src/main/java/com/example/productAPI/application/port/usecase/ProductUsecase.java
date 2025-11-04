package com.example.productAPI.application.port.usecase;

import com.example.productAPI.domain.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProductUsecase {
	Page<Product> findAllProducts(String name, Boolean active, Pageable pageable);
	Product findProductById(Long id);
	Product createProduct(Product product);
	Product updateProduct(Long id, Product productUpdated);
	void deleteProduct(Long id);
}
