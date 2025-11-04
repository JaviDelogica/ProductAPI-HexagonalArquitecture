package com.example.productAPI.infrastructure.adapter.out.persistence;

import com.example.productAPI.domain.model.Product;
import com.example.productAPI.infrastructure.adapter.out.entity.ProductEntity;
import com.example.productAPI.infrastructure.adapter.out.mapper.ProductEntityMapper;
import com.example.productAPI.infrastructure.repository.jpa.ProductJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductAdapterTest {

	@Mock
	private ProductJpaRepository productJpaRepository;

	@Mock
	private ProductEntityMapper productEntityMapper;

	@InjectMocks
	private ProductAdapter productAdapter;

	private Product product;
	private ProductEntity entity;

	@BeforeEach
	void setup() {
		product = new Product();
		product.setId(1L);
		product.setSku("SKU1");

		entity = new ProductEntity();
		entity.setId(1L);
		entity.setSku("SKU1");
	}

	@Test
	void createProduct_shouldSaveAndReturnMappedProduct() {
		when(productEntityMapper.mapToProductEntity(product)).thenReturn(entity);
		when(productJpaRepository.save(entity)).thenReturn(entity);
		when(productEntityMapper.mapToProduct(entity)).thenReturn(product);

		Product result = productAdapter.createProduct(product);

		assertEquals(product, result);
		verify(productJpaRepository).save(entity);
	}

	@Test
	void findAll_shouldReturnMappedProducts() {
		Page<ProductEntity> page = new PageImpl<>(List.of(entity));
		when(productJpaRepository.findAll(any(Pageable.class))).thenReturn(page);
		when(productEntityMapper.mapToProduct(entity)).thenReturn(product);

		Page<Product> result = productAdapter.findAll(PageRequest.of(0, 10));

		assertEquals(1, result.getTotalElements());
	}

	@Test
	void findByFilters_shouldReturnMappedProducts() {
		Page<ProductEntity> page = new PageImpl<>(List.of(entity));
		when(productJpaRepository.findByFilters("name", true, PageRequest.of(0, 5))).thenReturn(page);
		when(productEntityMapper.mapToProduct(entity)).thenReturn(product);

		Page<Product> result = productAdapter.findByFilters("name", true, PageRequest.of(0, 5));

		assertEquals(1, result.getTotalElements());
	}

	@Test
	void findProductById_shouldReturnMappedProduct() {
		when(productJpaRepository.findById(1L)).thenReturn(Optional.of(entity));
		when(productEntityMapper.mapToProduct(entity)).thenReturn(product);

		Optional<Product> result = productAdapter.findProductById(1L);

		assertTrue(result.isPresent());
	}

	@Test
	void findProductBySku_shouldReturnMappedProduct() {
		when(productJpaRepository.findBySku("SKU1")).thenReturn(Optional.of(entity));
		when(productEntityMapper.mapToProduct(entity)).thenReturn(product);

		Optional<Product> result = productAdapter.findProductBySku("SKU1");

		assertTrue(result.isPresent());
	}

	@Test
	void updateProduct_shouldSaveAndReturnMappedProduct() {
		when(productEntityMapper.mapToProductEntity(product)).thenReturn(entity);
		when(productJpaRepository.save(entity)).thenReturn(entity);
		when(productEntityMapper.mapToProduct(entity)).thenReturn(product);

		Product result = productAdapter.updateProduct(product);

		assertEquals(product, result);
	}

	@Test
	void deleteProduct_shouldCallRepositoryDelete() {
		when(productEntityMapper.mapToProductEntity(product)).thenReturn(entity);
		productAdapter.deleteProduct(product);
		verify(productJpaRepository).delete(entity);
	}
}
