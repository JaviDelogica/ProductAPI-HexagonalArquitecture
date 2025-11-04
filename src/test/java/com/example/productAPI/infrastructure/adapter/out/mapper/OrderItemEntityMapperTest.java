package com.example.productAPI.infrastructure.adapter.out.mapper;

import com.example.productAPI.domain.model.OrderItem;
import com.example.productAPI.infrastructure.adapter.out.entity.OrderEntity;
import com.example.productAPI.infrastructure.adapter.out.entity.OrderItemEntity;
import com.example.productAPI.infrastructure.adapter.out.entity.ProductEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class OrderItemEntityMapperTest {

	private OrderItemEntityMapper mapper;

	@BeforeEach
	void setUp() {
		mapper = Mappers.getMapper(OrderItemEntityMapper.class);
		assertNotNull(mapper, "Mapper instance should be created");
	}

	// ---------- mapToOrderItem ----------
	@Test
	void mapToOrderItem_whenEntityIsNull_thenReturnNull() {
		assertNull(mapper.mapToOrderItem(null));
	}

	@Test
	void mapToOrderItem_whenAllFieldsPresent_thenMapCorrectly() {
		OrderEntity orderEntity = new OrderEntity();
		orderEntity.setId(10L);

		ProductEntity productEntity = new ProductEntity();
		productEntity.setId(100L);
		productEntity.setName("Product A");

		OrderItemEntity entity = new OrderItemEntity();
		entity.setId(1L);
		entity.setOrderEntity(orderEntity);
		entity.setProductEntity(productEntity);
		entity.setQuantity(5);
		entity.setUnitPrice(BigDecimal.valueOf(19.99));

		OrderItem result = mapper.mapToOrderItem(entity);

		assertNotNull(result);
		assertEquals(1L, result.getId());
		assertEquals(10L, result.getOrderId());
		assertEquals(100L, result.getProductId());
		assertEquals("Product A", result.getProductName());
		assertEquals(5, result.getQuantity());
		assertEquals(BigDecimal.valueOf(19.99), result.getUnitPrice());
	}

	// ---------- mapToOrderItemEntity ----------
	@Test
	void mapToOrderItemEntity_whenItemIsNull_thenReturnNull() {
		assertNull(mapper.mapToOrderItemEntity(null));
	}

	@Test
	void mapToOrderItemEntity_whenAllFieldsPresent_thenMapCorrectly() {
		OrderItem orderItem = new OrderItem();
		orderItem.setId(3L);
		orderItem.setOrderId(20L);
		orderItem.setProductId(200L);
		orderItem.setProductName("Product B");
		orderItem.setQuantity(10);
		orderItem.setUnitPrice(BigDecimal.valueOf(5.5));

		OrderItemEntity result = mapper.mapToOrderItemEntity(orderItem);

		assertNotNull(result);
		assertEquals(3L, result.getId());
		assertNotNull(result.getOrderEntity());
		assertEquals(20L, result.getOrderEntity().getId());
		assertNotNull(result.getProductEntity());
		assertEquals(200L, result.getProductEntity().getId());
		assertEquals(10, result.getQuantity());
		assertEquals(BigDecimal.valueOf(5.5), result.getUnitPrice());
	}

	@Test
	void mapToOrderItemEntity_whenOrderOrProductIdsNull_thenHandleGracefully() {
		OrderItem orderItem = new OrderItem();
		orderItem.setId(4L);
		orderItem.setOrderId(null);
		orderItem.setProductId(null);
		orderItem.setQuantity(1);
		orderItem.setUnitPrice(BigDecimal.ONE);

		// MapStruct crea objetos con valores nulos internos,
		// no debería lanzar excepción, pero sí manejar nulos correctamente.
		OrderItemEntity result = mapper.mapToOrderItemEntity(orderItem);

		assertNotNull(result);
		assertEquals(4L, result.getId());
		assertNotNull(result.getOrderEntity());
		assertNull(result.getOrderEntity().getId());
		assertNotNull(result.getProductEntity());
		assertNull(result.getProductEntity().getId());
		assertEquals(1, result.getQuantity());
		assertEquals(BigDecimal.ONE, result.getUnitPrice());
	}
}
