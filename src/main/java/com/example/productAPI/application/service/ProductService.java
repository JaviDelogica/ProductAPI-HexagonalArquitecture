package com.example.productAPI.application.service;

import com.example.productAPI.application.port.repository.ProductRepositoryPort;
import com.example.productAPI.application.port.usecase.ProductUsecase;
import com.example.productAPI.domain.exception.ProductExistException;
import com.example.productAPI.domain.exception.ProductNotFoundException;
import com.example.productAPI.domain.model.Product;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;

@Slf4j
@Service
public class ProductService implements ProductUsecase {

	private final ProductRepositoryPort productRepositoryPort;

	public ProductService(ProductRepositoryPort productRepositoryPort) {
		this.productRepositoryPort = productRepositoryPort;
	}

	@Transactional
	@Override
	public Product createProduct(Product product) {
		log.debug("Creating product: {}", product);
		if (productRepositoryPort.findProductBySku(product.getSku()).isPresent())
			throw new ProductExistException(
					"api/products",
					"The product SKU: " + product.getSku() + " already exist",
					Map.of("field", "Product " + product.getSku(), "message", "A new product must to have a new SKU code")
			);
		log.info("Product created successfully: {}", product);
		return productRepositoryPort.createProduct(product);
	}

	@Override
	public Page<Product> findAllProducts(String name, Boolean active, Pageable pageable) {
		log.debug("Finding all products registered");
		if (name == null && active == null) {
			log.info("No filters applied, returning all products");
			return productRepositoryPort.findAll(pageable);
		}
		log.info("Filters applied to finder products - Name: {}, Active: {}", name, active);
		return productRepositoryPort.findByFilters(name, active, pageable);
	}

	@Override
	public Product findProductById(Long id) {
		log.info("Finding product by ID: {}", id);
		return productRepositoryPort.findProductById(id)
				.orElseThrow(() -> new ProductNotFoundException(
					"/api/products/" + id,
					"The product ["+id+"] not found ",
					Map.of("field", "ID: " + id, "message", "Must to be registered")
				));
	}

	@Transactional
	@Override
	public Product updateProduct(Long id, Product product) {
		log.debug("Updating product with ID: {}", id);
		Product updated = productRepositoryPort.findProductById(id)
				.orElseThrow(() -> new ProductNotFoundException(
						"/api/products/" + id,
						"The updated ["+id+"] not found ",
						Map.of("field", "ID: " + id, "message", "Must to be registered")
				));
		if (product.getName() != null) updated.setName(product.getName());
		if (product.getDescription() != null)updated.setDescription(product.getDescription());
		if (product.getPrice() != null)updated.setPrice(product.getPrice());
		if (product.getStock() != null)updated.setStock(product.getStock());
		updated.setActive(product.isActive());
		updated.setUpdatedAt(LocalDateTime.now());
		log.info("Product with ID: {} updated successfully", id);
		return productRepositoryPort.updateProduct(updated);
	}

	@Transactional
	@Override
	public void deleteProduct(Long id) {
		log.warn("Deleting product with ID: {}", id);
		Product productDeleted = productRepositoryPort.findProductById(id)
				.orElseThrow(() -> new ProductNotFoundException(
						"/api/products/" + id,
						"The product ["+id+"] not found ",
						Map.of("field", "ID: " + id, "message", "Must to be registered")
				));
		log.info("Product with ID: {} deleted successfully", id);
		productRepositoryPort.deleteProduct(productDeleted);
	}

}
