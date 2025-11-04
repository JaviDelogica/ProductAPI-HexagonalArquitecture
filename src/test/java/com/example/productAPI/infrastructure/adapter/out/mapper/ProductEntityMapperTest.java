package com.example.productAPI.infrastructure.adapter.out.mapper;

import com.example.productAPI.domain.model.Product;
import com.example.productAPI.infrastructure.adapter.out.entity.ProductEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = { ProductEntityMapperImpl.class })
class ProductEntityMapperTest {

	@Autowired
	private ProductEntityMapper mapper;

	private ProductEntity productEntity;
	private Product product;

	@BeforeEach
	void setUp() {
		productEntity = new ProductEntity();
		productEntity.setId(1L);
		productEntity.setSku("SKU-001");
		productEntity.setName("Test Product");
		productEntity.setDescription("A sample product");
		productEntity.setPrice(BigDecimal.valueOf(99.99));
		productEntity.setStock(10);
		productEntity.setActive(true);
		productEntity.setCreatedAt(LocalDateTime.of(2025, 1, 1, 10, 0));
		productEntity.setUpdatedAt(LocalDateTime.of(2025, 1, 2, 10, 0));

		product = new Product();
		product.setId(2L);
		product.setSku("SKU-002");
		product.setName("Mapped Product");
		product.setDescription("Mapped description");
		product.setPrice(BigDecimal.valueOf(45.5));
		product.setStock(5);
		product.setActive(false);
		product.setCreatedAt(LocalDateTime.of(2025, 2, 1, 10, 0));
		product.setUpdatedAt(LocalDateTime.of(2025, 2, 2, 10, 0));
	}

	// ---------- mapToProduct ----------
	@Test
	void mapToProduct_whenEntityIsNull_thenReturnNull() {
		assertNull(mapper.mapToProduct(null));
	}

	@Test
	void mapToProduct_whenEntityValid_thenMapAllFields() {
		Product mapped = mapper.mapToProduct(productEntity);

		assertNotNull(mapped);
		assertEquals(1L, mapped.getId());
		assertEquals("SKU-001", mapped.getSku());
		assertEquals("Test Product", mapped.getName());
		assertEquals("A sample product", mapped.getDescription());
		assertEquals(BigDecimal.valueOf(99.99), mapped.getPrice());
		assertEquals(10, mapped.getStock());
		assertTrue(mapped.isActive());
		assertEquals(LocalDateTime.of(2025, 1, 1, 10, 0), mapped.getCreatedAt());
		assertEquals(LocalDateTime.of(2025, 1, 2, 10, 0), mapped.getUpdatedAt());
	}

	// ---------- mapToProductEntity ----------
	@Test
	void mapToProductEntity_whenProductIsNull_thenReturnNull() {
		assertNull(mapper.mapToProductEntity(null));
	}

	@Test
	void mapToProductEntity_whenProductValid_thenMapAllFields() {
		ProductEntity mapped = mapper.mapToProductEntity(product);

		assertNotNull(mapped);
		assertEquals(2L, mapped.getId());
		assertEquals("SKU-002", mapped.getSku());
		assertEquals("Mapped Product", mapped.getName());
		assertEquals("Mapped description", mapped.getDescription());
		assertEquals(BigDecimal.valueOf(45.5), mapped.getPrice());
		assertEquals(5, mapped.getStock());
		assertFalse(mapped.isActive());
		assertEquals(LocalDateTime.of(2025, 2, 1, 10, 0), mapped.getCreatedAt());
		assertEquals(LocalDateTime.of(2025, 2, 2, 10, 0), mapped.getUpdatedAt());
	}

	// ---------- mapToProductList ----------
	@Test
	void mapToProductList_whenNull_thenReturnNull() {
		assertNull(mapper.mapToProductList(null));
	}

	@Test
	void mapToProductList_whenEmpty_thenReturnEmptyList() {
		List<Product> result = mapper.mapToProductList(List.of());
		assertNotNull(result);
		assertTrue(result.isEmpty());
	}

	@Test
	void mapToProductList_whenHasElements_thenMapEach() {
		ProductEntity e1 = new ProductEntity();
		e1.setId(10L);
		e1.setName("P1");
		ProductEntity e2 = new ProductEntity();
		e2.setId(20L);
		e2.setName("P2");

		List<Product> result = mapper.mapToProductList(List.of(e1, e2));

		assertEquals(2, result.size());
		assertEquals("P1", result.get(0).getName());
		assertEquals("P2", result.get(1).getName());
	}
}
