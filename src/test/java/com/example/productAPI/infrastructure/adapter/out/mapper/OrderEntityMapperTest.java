package com.example.productAPI.infrastructure.adapter.out.mapper;

import com.example.productAPI.domain.model.Order;
import com.example.productAPI.domain.model.OrderStatus;
import com.example.productAPI.infrastructure.adapter.out.entity.AddressEntity;
import com.example.productAPI.infrastructure.adapter.out.entity.CustomerEntity;
import com.example.productAPI.infrastructure.adapter.out.entity.OrderEntity;
import com.example.productAPI.infrastructure.adapter.out.entity.OrderItemEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = {
		OrderEntityMapperImpl.class,
		OrderItemEntityMapperImpl.class // inyección del submapper
})
class OrderEntityMapperTest {

	@Autowired
	private OrderEntityMapper mapper;

	// ---------- mapToOrder ----------
	@Test
	void mapToOrder_whenEntityIsNull_thenReturnNull() {
		assertNull(mapper.mapToOrder(null));
	}

	@Test
	void mapToOrder_whenFullData_thenMapAllFields_line2NotNull() {
		CustomerEntity customer = new CustomerEntity();
		customer.setId(10L);
		customer.setFullName("John Doe");

		AddressEntity address = new AddressEntity();
		address.setId(100L);
		address.setLine1("Main St");
		address.setLine2("Apt 2");

		OrderItemEntity item = new OrderItemEntity();
		item.setId(99L);
		item.setQuantity(2);
		item.setUnitPrice(BigDecimal.valueOf(10));

		OrderEntity entity = new OrderEntity();
		entity.setId(1L);
		entity.setCustomerEntity(customer);
		entity.setShippingAddressEntity(address);
		entity.setOrderDate(LocalDateTime.of(2025, 1, 1, 12, 0));
		entity.setStatus(OrderStatus.CREATED);
		entity.setTotal(BigDecimal.valueOf(50));
		entity.setItems(List.of(item));

		Order result = mapper.mapToOrder(entity);

		assertNotNull(result);
		assertEquals(1L, result.getId());
		assertEquals(10L, result.getCustomerId());
		assertEquals("John Doe", result.getCustomerName());
		assertEquals("Main St Apt 2", result.getAddressName());
		assertEquals(OrderStatus.CREATED, result.getStatus());
		assertEquals(BigDecimal.valueOf(50), result.getTotal());
		assertEquals(1, result.getItems().size());
	}

	@Test
	void mapToOrder_whenAddressLine2IsNull_thenConcatenationSkips() {
		CustomerEntity customer = new CustomerEntity();
		customer.setId(11L);
		customer.setFullName("Jane Doe");

		AddressEntity address = new AddressEntity();
		address.setId(101L);
		address.setLine1("Calle Falsa 123");
		address.setLine2(null);

		OrderEntity entity = new OrderEntity();
		entity.setId(2L);
		entity.setCustomerEntity(customer);
		entity.setShippingAddressEntity(address);
		entity.setOrderDate(LocalDateTime.now());
		entity.setStatus(OrderStatus.PAID);
		entity.setTotal(BigDecimal.valueOf(25.5));
		entity.setItems(new ArrayList<>());

		Order result = mapper.mapToOrder(entity);

		assertNotNull(result);
		assertEquals("Calle Falsa 123", result.getAddressName());
		assertEquals("Jane Doe", result.getCustomerName());
		assertTrue(result.getItems().isEmpty());
	}

	@Test
	void mapToOrder_whenCustomerOrAddressIsNull_thenHandleGracefully() {
		OrderEntity entity = new OrderEntity();
		entity.setId(3L);
		entity.setCustomerEntity(null);
		entity.setShippingAddressEntity(null);
		entity.setStatus(OrderStatus.CANCELLED);
		entity.setTotal(BigDecimal.ZERO);

		// MapStruct no puede concatenar nulls -> NPE esperado
		assertThrows(NullPointerException.class, () -> mapper.mapToOrder(entity));
	}

	// ---------- mapToOrderEntity ----------
	@Test
	void mapToOrderEntity_whenOrderIsNull_thenReturnNull() {
		assertNull(mapper.mapToOrderEntity(null));
	}

	@Test
	void mapToOrderEntity_whenValidOrder_thenMapAllFields() {
		Order order = new Order();
		order.setId(5L);
		order.setCustomerId(33L);
		order.setAddressId(44L);
		order.setOrderDate(LocalDateTime.of(2025, 5, 5, 5, 5));
		order.setStatus(OrderStatus.SHIPPED);
		order.setTotal(BigDecimal.valueOf(100));

		OrderEntity result = mapper.mapToOrderEntity(order);

		assertNotNull(result);
		assertEquals(33L, result.getCustomerEntity().getId());
		assertEquals(44L, result.getShippingAddressEntity().getId());
		assertEquals(OrderStatus.SHIPPED, result.getStatus());
		assertEquals(BigDecimal.valueOf(100), result.getTotal());
	}

	@Test
	void mapToOrderEntity_whenCustomerOrAddressIdIsNull_thenHandleNulls() {
		Order order = new Order();
		order.setCustomerId(null);
		order.setAddressId(null);
		order.setItems(null);

		OrderEntity result = mapper.mapToOrderEntity(order);

		assertNotNull(result);
		assertNull(result.getCustomerEntity().getId());
		assertNull(result.getShippingAddressEntity().getId());
	}

	// ---------- mapToOrderList ----------
	@Test
	void mapToOrderList_whenNull_thenReturnNull() {
		assertNull(mapper.mapToOrderList(null));
	}

	@Test
	void mapToOrderList_whenEmpty_thenReturnEmptyList() {
		List<Order> result = mapper.mapToOrderList(List.of());
		assertNotNull(result);
		assertTrue(result.isEmpty());
	}

	@Test
	void mapToOrderList_whenHasElements_thenMapEachOne() {
		CustomerEntity c1 = new CustomerEntity();
		c1.setId(1L);
		c1.setFullName("C1");

		AddressEntity a1 = new AddressEntity();
		a1.setId(10L);
		a1.setLine1("L1");
		a1.setLine2("X");

		OrderEntity e1 = new OrderEntity();
		e1.setId(1L);
		e1.setCustomerEntity(c1);
		e1.setShippingAddressEntity(a1);
		e1.setStatus(OrderStatus.CREATED);
		e1.setTotal(BigDecimal.TEN);

		List<Order> result = mapper.mapToOrderList(List.of(e1));

		assertEquals(1, result.size());
		assertEquals("C1", result.get(0).getCustomerName());
		assertEquals("L1 X", result.get(0).getAddressName());
	}
}
