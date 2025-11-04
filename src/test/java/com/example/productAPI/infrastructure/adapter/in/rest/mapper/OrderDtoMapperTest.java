package com.example.productAPI.infrastructure.adapter.in.rest.mapper;

import com.example.productAPI.domain.model.Order;
import com.example.productAPI.domain.model.OrderItem;
import com.example.productAPI.domain.model.OrderStatus;
import com.example.productAPI.infrastructure.adapter.in.rest.dto.order.OrderCreatedDto;
import com.example.productAPI.infrastructure.adapter.in.rest.dto.order.OrderResponseDto;
import com.example.productAPI.infrastructure.adapter.in.rest.dto.orderItem.OrderItemCreatedDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = {
		OrderDtoMapperImpl.class,
		OrderItemDtoMapperImpl.class
})
class OrderDtoMapperTest {

	@Autowired
	private OrderDtoMapper mapper;

	// ---------- mapToOrder ----------
	@Test
	void mapToOrder_whenCreatedDtoIsNull_thenReturnNull() {
		assertNull(mapper.mapToOrder(null));
	}

	@Test
	void mapToOrder_whenValidDto_thenMapAllFieldsIncludingItems() {
		OrderItemCreatedDto itemDto = new OrderItemCreatedDto();
		itemDto.setProductId(1L);
		itemDto.setQuantity(2);

		OrderCreatedDto dto = new OrderCreatedDto();
		dto.setCustomerId(10L);
		dto.setAddressId(20L);
		dto.setLines(List.of(itemDto));

		Order result = mapper.mapToOrder(dto);

		assertNotNull(result);
		assertEquals(10L, result.getCustomerId());
		assertEquals(20L, result.getAddressId());
		assertNotNull(result.getItems());
		assertEquals(1, result.getItems().size());
		assertEquals(1L, result.getItems().get(0).getProductId());
	}

	// ---------- mapToOrderResponse ----------
	@Test
	void mapToOrderResponse_whenOrderIsNull_thenReturnNull() {
		assertNull(mapper.mapToOrderResponse(null));
	}

	@Test
	void mapToOrderResponse_whenValidOrder_thenMapAllFields() {
		OrderItem item = new OrderItem();
		item.setId(5L);
		item.setProductId(100L);
		item.setProductName("Pizza");
		item.setQuantity(2);
		item.setUnitPrice(BigDecimal.valueOf(12.0));

		Order order = new Order();
		order.setId(1L);
		order.setCustomerId(10L);
		order.setAddressId(20L);
		order.setOrderDate(LocalDateTime.now());
		order.setStatus(OrderStatus.PAID);
		order.setTotal(BigDecimal.valueOf(24.0));
		order.setItems(List.of(item));

		OrderResponseDto result = mapper.mapToOrderResponse(order);

		assertNotNull(result);
		assertEquals(1L, result.getId());
		assertEquals(10L, result.getCustomerId());
		assertEquals(20L, result.getAddressId());
		assertEquals(OrderStatus.PAID, result.getStatus());
		assertEquals(BigDecimal.valueOf(24.0), result.getTotal());
		assertNotNull(result.getItems());
		assertEquals("Pizza", result.getItems().get(0).getProductName());
	}

	// ---------- mapToOrderResponseList ----------
	@Test
	void mapToOrderResponseList_whenNull_thenReturnNull() {
		assertNull(mapper.mapToOrderResponseList(null));
	}

	@Test
	void mapToOrderResponseList_whenEmpty_thenReturnEmptyList() {
		List<OrderResponseDto> result = mapper.mapToOrderResponseList(List.of());
		assertNotNull(result);
		assertTrue(result.isEmpty());
	}

	@Test
	void mapToOrderResponseList_whenHasElements_thenMapEach() {
		Order o1 = new Order();
		o1.setId(1L);
		o1.setCustomerId(1L);
		o1.setAddressId(2L);
		o1.setStatus(OrderStatus.CREATED);
		o1.setTotal(BigDecimal.TEN);

		Order o2 = new Order();
		o2.setId(2L);
		o2.setCustomerId(2L);
		o2.setAddressId(3L);
		o2.setStatus(OrderStatus.SHIPPED);
		o2.setTotal(BigDecimal.valueOf(30));

		List<OrderResponseDto> result = mapper.mapToOrderResponseList(List.of(o1, o2));

		assertEquals(2, result.size());
		assertEquals(OrderStatus.CREATED, result.get(0).getStatus());
		assertEquals(OrderStatus.SHIPPED, result.get(1).getStatus());
	}
}
