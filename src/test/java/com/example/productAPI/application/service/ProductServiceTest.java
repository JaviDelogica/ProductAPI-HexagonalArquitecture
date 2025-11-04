package com.example.productAPI.application.service;

import com.example.productAPI.application.port.repository.ProductRepositoryPort;
import com.example.productAPI.domain.exception.ProductExistException;
import com.example.productAPI.domain.exception.ProductNotFoundException;
import com.example.productAPI.domain.model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

	@Mock
	ProductRepositoryPort productRepositoryPort;

	@InjectMocks
	ProductService productService;

	Product product;

	@BeforeEach
	void setup() {
		product = new Product();
		product.setId(1L);
		product.setSku("SKU123");
		product.setName("Test Product");
		product.setDescription("Description");
		product.setPrice(BigDecimal.valueOf(10));
		product.setStock(5);
		product.setActive(true);
	}

	// ---------- CREATE PRODUCT ----------
	@Test
	void createProduct_whenSkuExists_thenThrowException() {
		when(productRepositoryPort.findProductBySku("SKU123"))
				.thenReturn(Optional.of(product));

		assertThrows(ProductExistException.class, () -> productService.createProduct(product));
		verify(productRepositoryPort, never()).createProduct(any());
	}

	@Test
	void createProduct_whenSkuUnique_thenCreateSuccessfully() {
		when(productRepositoryPort.findProductBySku("SKU123")).thenReturn(Optional.empty());
		when(productRepositoryPort.createProduct(product)).thenReturn(product);

		Product result = productService.createProduct(product);

		assertEquals(product, result);
		verify(productRepositoryPort).createProduct(product);
	}

	// ---------- FIND ALL PRODUCTS ----------
	@Test
	void findAllProducts_whenNoFilters_thenReturnAll() {
		Page<Product> mockPage = new PageImpl<>(List.of(product));
		when(productRepositoryPort.findAll(any())).thenReturn(mockPage);

		Page<Product> result = productService.findAllProducts(null, null, PageRequest.of(0, 10));

		assertEquals(1, result.getTotalElements());
		verify(productRepositoryPort).findAll(any());
	}

	@Test
	void findAllProducts_whenOnlyNameProvided_thenReturnFiltered() {
		Page<Product> mockPage = new PageImpl<>(List.of(product));
		when(productRepositoryPort.findByFilters("Test", null, PageRequest.of(0, 10)))
				.thenReturn(mockPage);

		Page<Product> result = productService.findAllProducts("Test", null, PageRequest.of(0, 10));

		assertEquals(1, result.getTotalElements());
		verify(productRepositoryPort).findByFilters("Test", null, PageRequest.of(0, 10));
	}

	@Test
	void findAllProducts_whenOnlyActiveProvided_thenReturnFiltered() {
		Page<Product> mockPage = new PageImpl<>(List.of(product));
		when(productRepositoryPort.findByFilters(null, true, PageRequest.of(0, 10)))
				.thenReturn(mockPage);

		Page<Product> result = productService.findAllProducts(null, true, PageRequest.of(0, 10));

		assertEquals(1, result.getTotalElements());
		verify(productRepositoryPort).findByFilters(null, true, PageRequest.of(0, 10));
	}

	@Test
	void findAllProducts_whenBothFiltersProvided_thenReturnFiltered() {
		Page<Product> mockPage = new PageImpl<>(List.of(product));
		when(productRepositoryPort.findByFilters("Test", true, PageRequest.of(0, 10)))
				.thenReturn(mockPage);

		Page<Product> result = productService.findAllProducts("Test", true, PageRequest.of(0, 10));

		assertEquals(1, result.getTotalElements());
		verify(productRepositoryPort).findByFilters("Test", true, PageRequest.of(0, 10));
	}

	// ---------- FIND PRODUCT BY ID ----------
	@Test
	void findProductById_whenFound_thenReturnProduct() {
		when(productRepositoryPort.findProductById(1L)).thenReturn(Optional.of(product));

		Product result = productService.findProductById(1L);

		assertEquals(product, result);
	}

	@Test
	void findProductById_whenNotFound_thenThrowException() {
		when(productRepositoryPort.findProductById(1L)).thenReturn(Optional.empty());

		assertThrows(ProductNotFoundException.class, () -> productService.findProductById(1L));
	}

	// ---------- UPDATE PRODUCT ----------
	@Test
	void updateProduct_whenFound_thenUpdateAllFields() {
		Product updates = new Product();
		updates.setName("Updated");
		updates.setDescription("New Desc");
		updates.setPrice(BigDecimal.valueOf(20));
		updates.setStock(99);
		updates.setActive(false);

		when(productRepositoryPort.findProductById(1L)).thenReturn(Optional.of(product));
		when(productRepositoryPort.updateProduct(any())).thenAnswer(inv -> inv.getArgument(0));

		Product result = productService.updateProduct(1L, updates);

		assertEquals("Updated", result.getName());
		assertEquals("New Desc", result.getDescription());
		assertEquals(BigDecimal.valueOf(20), result.getPrice());
		assertEquals(99, result.getStock());
		assertFalse(result.isActive());
		assertNotNull(result.getUpdatedAt());
		verify(productRepositoryPort).updateProduct(any());
	}

	@Test
	void updateProduct_whenSomeFieldsAreNull_thenOnlyActiveUpdated() {
		Product partial = new Product();
		partial.setName(null);
		partial.setDescription(null);
		partial.setPrice(null);
		partial.setStock(null);
		partial.setActive(true); // Only active should change

		when(productRepositoryPort.findProductById(1L)).thenReturn(Optional.of(product));
		when(productRepositoryPort.updateProduct(any())).thenAnswer(i -> i.getArgument(0));

		Product result = productService.updateProduct(1L, partial);

		// Nothing changed except active and updatedAt
		assertTrue(result.isActive());
		assertNotNull(result.getUpdatedAt());
		verify(productRepositoryPort).updateProduct(any());
	}

	@Test
	void updateProduct_whenNotFound_thenThrowException() {
		when(productRepositoryPort.findProductById(1L)).thenReturn(Optional.empty());
		assertThrows(ProductNotFoundException.class, () -> productService.updateProduct(1L, product));
	}

	// ---------- DELETE PRODUCT ----------
	@Test
	void deleteProduct_whenFound_thenDelete() {
		when(productRepositoryPort.findProductById(1L)).thenReturn(Optional.of(product));
		doNothing().when(productRepositoryPort).deleteProduct(product);

		productService.deleteProduct(1L);

		verify(productRepositoryPort).deleteProduct(product);
	}

	@Test
	void deleteProduct_whenNotFound_thenThrowException() {
		when(productRepositoryPort.findProductById(1L)).thenReturn(Optional.empty());
		assertThrows(ProductNotFoundException.class, () -> productService.deleteProduct(1L));
	}
}
