package com.example.productAPI.infrastructure.adapter.in.rest.mapper;

import com.example.productAPI.domain.model.OrderItem;
import com.example.productAPI.infrastructure.adapter.in.rest.dto.orderItem.OrderItemCreatedDto;
import com.example.productAPI.infrastructure.adapter.in.rest.dto.orderItem.OrderItemResponseDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = {OrderItemDtoMapperImpl.class})
class OrderItemDtoMapperTest {

	@Autowired
	private OrderItemDtoMapper mapper;

	// ---------- mapToOrderItem ----------
	@Test
	void mapToOrderItem_whenCreatedDtoIsNull_thenReturnNull() {
		assertNull(mapper.mapToOrderItem(null));
	}

	@Test
	void mapToOrderItem_whenValidDto_thenMapFields() {
		OrderItemCreatedDto dto = new OrderItemCreatedDto();
		dto.setProductId(10L);
		dto.setQuantity(3);

		OrderItem result = mapper.mapToOrderItem(dto);

		assertNotNull(result);
		assertEquals(10L, result.getProductId());
		assertEquals(3, result.getQuantity());
	}

	// ---------- mapToOrderResponseDto ----------
	@Test
	void mapToOrderResponseDto_whenOrderItemIsNull_thenReturnNull() {
		assertNull(mapper.mapToOrderResponseDto(null));
	}

	@Test
	void mapToOrderResponseDto_whenValidOrderItem_thenMapFields() {
		OrderItem item = new OrderItem();
		item.setId(1L);
		item.setProductId(22L);
		item.setProductName("Test Product");
		item.setQuantity(5);
		item.setUnitPrice(BigDecimal.valueOf(12.5));

		OrderItemResponseDto result = mapper.mapToOrderResponseDto(item);

		assertNotNull(result);
		assertEquals("Test Product", result.getProductName());
		assertEquals(22L, result.getProductId());
		assertEquals(5, result.getQuantity());
		assertEquals(BigDecimal.valueOf(12.5), result.getUnitPrice());
	}
}
