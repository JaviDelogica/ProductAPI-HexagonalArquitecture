package com.example.productAPI.infrastructure.adapter.in.rest.mapper;

import com.example.productAPI.domain.model.Product;
import com.example.productAPI.infrastructure.adapter.in.rest.dto.product.ProductCreatedDto;
import com.example.productAPI.infrastructure.adapter.in.rest.dto.product.ProductResponseDto;
import com.example.productAPI.infrastructure.adapter.in.rest.dto.product.ProductUpdatedDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ProductDtoMapperTest {

	private ProductDtoMapper mapper;

	@BeforeEach
	void setUp() {
		mapper = Mappers.getMapper(ProductDtoMapper.class);
		assertNotNull(mapper);
	}

	// ---------- mapToProduct ----------
	@Test
	void mapToProduct_whenCreatedDtoIsNull_thenReturnNull() {
		assertNull(mapper.mapToProduct((ProductCreatedDto) null));
	}

	@Test
	void mapToProduct_whenUpdatedDtoIsNull_thenReturnNull() {
		assertNull(mapper.mapToProduct((ProductUpdatedDto) null));
	}

	@Test
	void mapToProduct_whenCreatedDtoValid_thenMapFields() {
		ProductCreatedDto dto = new ProductCreatedDto();
		dto.setSku("SKU1");
		dto.setName("Coffee");
		dto.setPrice(BigDecimal.TEN);
		dto.setStock(5);

		Product result = mapper.mapToProduct(dto);

		assertNotNull(result);
		assertEquals("SKU1", result.getSku());
		assertEquals("Coffee", result.getName());
		assertEquals(5, result.getStock());
	}

	@Test
	void mapToProduct_whenUpdatedDtoValid_thenMapFields() {
		ProductUpdatedDto dto = new ProductUpdatedDto();
		dto.setName("Tea");
		dto.setPrice(BigDecimal.valueOf(2.5));

		Product result = mapper.mapToProduct(dto);

		assertNotNull(result);
		assertEquals("Tea", result.getName());
		assertEquals(BigDecimal.valueOf(2.5), result.getPrice());
	}

	// ---------- mapToProductResponseDto ----------
	@Test
	void mapToProductResponseDto_whenProductIsNull_thenReturnNull() {
		assertNull(mapper.mapToProductResponseDto(null));
	}

	@Test
	void mapToProductResponseDto_whenValidProduct_thenMapFields() {
		Product p = new Product();
		p.setId(1L);
		p.setName("Milk");
		p.setSku("SKU-M");
		p.setStock(3);

		ProductResponseDto result = mapper.mapToProductResponseDto(p);

		assertNotNull(result);
		assertEquals("Milk", result.getName());
		assertEquals("SKU-M", result.getSku());
		assertEquals(3, result.getStock());
	}

	// ---------- mapToProductResponseDtoList ----------
	@Test
	void mapToProductResponseDtoList_whenNull_thenReturnNull() {
		assertNull(mapper.mapToProductResponseDtoList(null));
	}

	@Test
	void mapToProductResponseDtoList_whenEmpty_thenReturnEmptyList() {
		List<ProductResponseDto> result = mapper.mapToProductResponseDtoList(List.of());
		assertNotNull(result);
		assertTrue(result.isEmpty());
	}

	@Test
	void mapToProductResponseDtoList_whenHasElements_thenMapEach() {
		Product p = new Product();
		p.setId(5L);
		p.setName("Water");
		List<ProductResponseDto> result = mapper.mapToProductResponseDtoList(List.of(p));
		assertEquals(1, result.size());
		assertEquals("Water", result.get(0).getName());
	}
}
