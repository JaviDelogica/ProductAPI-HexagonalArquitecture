package com.example.productAPI.infrastructure.adapter.in.rest.controller;

import com.example.productAPI.application.port.usecase.ProductUsecase;
import com.example.productAPI.domain.model.Product;
import com.example.productAPI.infrastructure.adapter.in.rest.dto.product.ProductCreatedDto;
import com.example.productAPI.infrastructure.adapter.in.rest.dto.product.ProductUpdatedDto;
import com.example.productAPI.infrastructure.adapter.in.rest.dto.product.ProductResponseDto;
import com.example.productAPI.infrastructure.adapter.in.rest.mapper.ProductDtoMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/products")
public class ProductController {

	private final ProductUsecase productUsecase;
	private final ProductDtoMapper productDtoMapper;

	public ProductController(ProductUsecase productUsecase, ProductDtoMapper productDtoMapper) {
		this.productUsecase = productUsecase;
		this.productDtoMapper = productDtoMapper;
	}

	@PostMapping
	public ResponseEntity<ProductResponseDto> createProduct(@RequestBody ProductCreatedDto body) {
		log.debug("Request POST /api/products with body: {}", body);
		Product product = productDtoMapper.mapToProduct(body);
		ProductResponseDto response = productDtoMapper.mapToProductResponseDto(productUsecase.createProduct(product));
		log.info("Product created with id: {}", response.getId());
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	@GetMapping
	public ResponseEntity<Page<ProductResponseDto>> findProducts(
			@RequestParam(required = false) String name,
			@RequestParam(required = false) Boolean active,
			Pageable pageable) {
		log.debug("Request GET /api/products with name: {}, active: {}, pageable: {}", name, active, pageable);
		Page<Product> products = productUsecase.findAllProducts(name, active, pageable);
		Page<ProductResponseDto> response = products.map(productDtoMapper::mapToProductResponseDto);
		log.info("Found {} products", response.getTotalElements());
		return ResponseEntity.ok(response);
	}

	@GetMapping("/{id}")
	public ResponseEntity<ProductResponseDto> findProductById(@PathVariable Long id) {
		log.debug("Request GET /api/products/{} ", id);
		Product product = productUsecase.findProductById(id);
		ProductResponseDto response = productDtoMapper.mapToProductResponseDto(product);
		log.info("Found product with id: {}", response.getId());
		return ResponseEntity.ok(response);
	}

	@PutMapping("/{id}")
	public ResponseEntity<ProductResponseDto> updateProduct(@PathVariable Long id, @RequestBody ProductUpdatedDto body) {
		log.debug("Request PUT /api/products/{} with body: {}", id, body);
		Product product = productUsecase.updateProduct(id, productDtoMapper.mapToProduct(body));
		ProductResponseDto response = productDtoMapper.mapToProductResponseDto(product);
		log.info("Updated product with id: {}", response.getId());
		return ResponseEntity.ok(response);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
		log.debug("Request DELETE /api/products/{} ", id);
		productUsecase.deleteProduct(id);
		log.info("Deleted product with id: {}", id);
		return ResponseEntity.noContent().build();
	}

}
