package com.example.productAPI.infrastructure.adapter.in.rest.controller;

import com.example.productAPI.application.port.usecase.ProductUsecase;
import com.example.productAPI.domain.model.Product;
import com.example.productAPI.infrastructure.adapter.in.rest.dto.product.ProductCreatedDto;
import com.example.productAPI.infrastructure.adapter.in.rest.dto.product.ProductResponseDto;
import com.example.productAPI.infrastructure.adapter.in.rest.dto.product.ProductUpdatedDto;
import com.example.productAPI.infrastructure.adapter.in.rest.mapper.ProductDtoMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductControllerTest {

	@Mock
	private ProductUsecase productUsecase;

	@Mock
	private ProductDtoMapper productDtoMapper;

	@InjectMocks
	private ProductController productController;

	private Product product;
	private ProductResponseDto responseDto;

	@BeforeEach
	void setup() {
		product = new Product();
		product.setId(1L);
		product.setSku("SKU123");
		product.setName("Product Test");
		product.setPrice(BigDecimal.valueOf(10));
		product.setStock(5);
		product.setActive(true);

		responseDto = new ProductResponseDto();
		responseDto.setId(1L);
		responseDto.setSku("SKU123");
		responseDto.setName("Product Test");
		responseDto.setPrice(BigDecimal.valueOf(10));
		responseDto.setStock(5);
	}

	// ---------- POST /api/products ----------
	@Test
	void createProduct_shouldReturnCreatedResponse() {
		ProductCreatedDto createdDto = new ProductCreatedDto();

		when(productDtoMapper.mapToProduct(createdDto)).thenReturn(product);
		when(productUsecase.createProduct(product)).thenReturn(product);
		when(productDtoMapper.mapToProductResponseDto(product)).thenReturn(responseDto);

		ResponseEntity<ProductResponseDto> response = productController.createProduct(createdDto);

		assertEquals(HttpStatus.CREATED, response.getStatusCode());
		assertEquals(responseDto, response.getBody());
		verify(productUsecase).createProduct(product);
		verify(productDtoMapper).mapToProductResponseDto(product);
	}

	// ---------- GET /api/products ----------
	@Test
	void findProducts_shouldReturnPagedResponse() {
		Page<Product> page = new PageImpl<>(List.of(product));
		when(productUsecase.findAllProducts(eq("Test"), eq(true), any())).thenReturn(page);
		when(productDtoMapper.mapToProductResponseDto(any())).thenReturn(responseDto);

		ResponseEntity<Page<ProductResponseDto>> response =
				productController.findProducts("Test", true, PageRequest.of(0, 10));

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertEquals(1, response.getBody().getTotalElements());
		verify(productUsecase).findAllProducts(eq("Test"), eq(true), any());
	}

	// ---------- GET /api/products/{id} ----------
	@Test
	void findProductById_shouldReturnProduct() {
		when(productUsecase.findProductById(1L)).thenReturn(product);
		when(productDtoMapper.mapToProductResponseDto(product)).thenReturn(responseDto);

		ResponseEntity<ProductResponseDto> response = productController.findProductById(1L);

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertEquals(responseDto, response.getBody());
		verify(productUsecase).findProductById(1L);
	}

	// ---------- PUT /api/products/{id} ----------
	@Test
	void updateProduct_shouldReturnUpdatedResponse() {
		ProductUpdatedDto updatedDto = new ProductUpdatedDto();
		Product updatedProduct = new Product();
		updatedProduct.setId(1L);
		updatedProduct.setName("Updated Product");

		ProductResponseDto updatedResponse = new ProductResponseDto();
		updatedResponse.setId(1L);
		updatedResponse.setName("Updated Product");

		when(productDtoMapper.mapToProduct(updatedDto)).thenReturn(updatedProduct);
		when(productUsecase.updateProduct(1L, updatedProduct)).thenReturn(updatedProduct);
		when(productDtoMapper.mapToProductResponseDto(updatedProduct)).thenReturn(updatedResponse);

		ResponseEntity<ProductResponseDto> response = productController.updateProduct(1L, updatedDto);

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertEquals("Updated Product", response.getBody().getName());
		verify(productUsecase).updateProduct(1L, updatedProduct);
		verify(productDtoMapper).mapToProductResponseDto(updatedProduct);
	}

	// ---------- DELETE /api/products/{id} ----------
	@Test
	void deleteProduct_shouldReturnNoContent() {
		doNothing().when(productUsecase).deleteProduct(1L);

		ResponseEntity<Void> response = productController.deleteProduct(1L);

		assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
		verify(productUsecase).deleteProduct(1L);
	}
}
