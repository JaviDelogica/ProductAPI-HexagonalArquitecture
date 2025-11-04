package com.example.productAPI.infrastructure.adapter.out.persistence;

import com.example.productAPI.domain.model.Order;
import com.example.productAPI.domain.model.OrderStatus;
import com.example.productAPI.infrastructure.adapter.out.entity.OrderEntity;
import com.example.productAPI.infrastructure.adapter.out.entity.OrderItemEntity;
import com.example.productAPI.infrastructure.adapter.out.mapper.OrderEntityMapper;
import com.example.productAPI.infrastructure.repository.jpa.OrderJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderAdapterTest {

	@Mock
	private OrderJpaRepository orderJpaRepository;

	@Mock
	private OrderEntityMapper orderEntityMapper;

	@InjectMocks
	private OrderAdapter orderAdapter;

	private Order order;
	private OrderEntity entity;

	@BeforeEach
	void setup() {
		order = new Order();
		order.setId(1L);

		entity = new OrderEntity();
		entity.setId(1L);
	}

	// ---------- CREATE ORDER ----------
	@Test
	void createOrder_whenHasItems_thenSetOrderEntityAndSave() {
		OrderItemEntity item = new OrderItemEntity();
		entity.setItems(List.of(item));

		when(orderEntityMapper.mapToOrderEntity(order)).thenReturn(entity);
		when(orderJpaRepository.save(entity)).thenReturn(entity);
		when(orderEntityMapper.mapToOrder(entity)).thenReturn(order);

		Order result = orderAdapter.createOrder(order);

		assertEquals(order, result);
		assertEquals(entity, item.getOrderEntity());
		verify(orderJpaRepository).save(entity);
		verify(orderEntityMapper).mapToOrderEntity(order);
		verify(orderEntityMapper).mapToOrder(entity);
	}

	@Test
	void createOrder_whenItemsNull_thenSkipSettingAndSave() {
		entity.setItems(null); // rama no cubierta en test anterior

		when(orderEntityMapper.mapToOrderEntity(order)).thenReturn(entity);
		when(orderJpaRepository.save(entity)).thenReturn(entity);
		when(orderEntityMapper.mapToOrder(entity)).thenReturn(order);

		Order result = orderAdapter.createOrder(order);

		assertEquals(order, result);
		verify(orderJpaRepository).save(entity);
		verify(orderEntityMapper).mapToOrderEntity(order);
		verify(orderEntityMapper).mapToOrder(entity);
	}

	// ---------- FIND ALL ----------
	@Test
	void findAll_shouldReturnMappedOrders() {
		when(orderJpaRepository.findAll()).thenReturn(List.of(entity));
		when(orderEntityMapper.mapToOrderList(List.of(entity))).thenReturn(List.of(order));

		List<Order> result = orderAdapter.findAll();

		assertEquals(1, result.size());
		assertEquals(order, result.get(0));
		verify(orderJpaRepository).findAll();
		verify(orderEntityMapper).mapToOrderList(List.of(entity));
	}

	// ---------- FIND BY FILTERS ----------
	@Test
	void findOrdersByFilters_shouldReturnMappedOrders() {
		when(orderJpaRepository.findOrdersByFilters(any(), any(), any(), any())).thenReturn(List.of(entity));
		when(orderEntityMapper.mapToOrderList(List.of(entity))).thenReturn(List.of(order));

		List<Order> result = orderAdapter.findOrdersByFilters(1L, LocalDateTime.now(), LocalDateTime.now(), OrderStatus.CREATED);

		assertEquals(1, result.size());
		verify(orderJpaRepository).findOrdersByFilters(any(), any(), any(), any());
		verify(orderEntityMapper).mapToOrderList(List.of(entity));
	}

	// ---------- FIND BY ID ----------
	@Test
	void findOrderById_whenFound_thenReturnMappedOrder() {
		when(orderJpaRepository.findById(1L)).thenReturn(Optional.of(entity));
		when(orderEntityMapper.mapToOrder(entity)).thenReturn(order);

		Optional<Order> result = orderAdapter.findOrderById(1L);

		assertTrue(result.isPresent());
		assertEquals(order, result.get());
		verify(orderJpaRepository).findById(1L);
		verify(orderEntityMapper).mapToOrder(entity);
	}

	@Test
	void findOrderById_whenEmpty_thenReturnEmptyOptional() {
		when(orderJpaRepository.findById(1L)).thenReturn(Optional.empty());

		Optional<Order> result = orderAdapter.findOrderById(1L);

		assertTrue(result.isEmpty());
		verify(orderJpaRepository).findById(1L);
		verify(orderEntityMapper, never()).mapToOrder(any());
	}

	// ---------- UPDATE ORDER ----------
	@Test
	void updateOrder_shouldMapSaveAndReturnMappedOrder() {
		when(orderEntityMapper.mapToOrderEntity(order)).thenReturn(entity);
		when(orderJpaRepository.save(entity)).thenReturn(entity);
		when(orderEntityMapper.mapToOrder(entity)).thenReturn(order);

		Order result = orderAdapter.updateOrder(order);

		assertEquals(order, result);
		verify(orderEntityMapper).mapToOrderEntity(order);
		verify(orderJpaRepository).save(entity);
		verify(orderEntityMapper).mapToOrder(entity);
	}
}
