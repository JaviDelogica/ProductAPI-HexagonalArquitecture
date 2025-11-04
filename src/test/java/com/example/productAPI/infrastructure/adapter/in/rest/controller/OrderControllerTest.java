package com.example.productAPI.infrastructure.adapter.in.rest.controller;

import com.example.productAPI.application.port.usecase.OrderUsecase;
import com.example.productAPI.domain.model.Order;
import com.example.productAPI.domain.model.OrderStatus;
import com.example.productAPI.infrastructure.adapter.in.rest.dto.order.OrderCreatedDto;
import com.example.productAPI.infrastructure.adapter.in.rest.dto.order.OrderResponseDto;
import com.example.productAPI.infrastructure.adapter.in.rest.mapper.OrderDtoMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderControllerTest {

	@Mock
	private OrderUsecase orderUsecase;
	@Mock
	private OrderDtoMapper orderDtoMapper;

	@InjectMocks
	private OrderController orderController;

	private Order order;
	private OrderResponseDto responseDto;

	@BeforeEach
	void setup() {
		order = new Order();
		order.setId(1L);
		order.setStatus(OrderStatus.CREATED);

		responseDto = new OrderResponseDto();
		responseDto.setId(1L);
		responseDto.setStatus(OrderStatus.CREATED);
	}

	// ---------- POST /api/orders ----------
	@Test
	void createOrder_shouldReturnOkResponse() {
		OrderCreatedDto createdDto = new OrderCreatedDto();

		when(orderDtoMapper.mapToOrder(createdDto)).thenReturn(order);
		when(orderUsecase.createOrder(order)).thenReturn(order);
		when(orderDtoMapper.mapToOrderResponse(order)).thenReturn(responseDto);

		ResponseEntity<OrderResponseDto> response = orderController.createOrder(createdDto);

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertEquals(responseDto, response.getBody());
		verify(orderUsecase).createOrder(order);
		verify(orderDtoMapper).mapToOrderResponse(order);
	}

	// ---------- GET /api/orders ----------
	@Test
	void findAllOrders_shouldReturnListResponse() {
		List<Order> orders = List.of(order);
		List<OrderResponseDto> dtoList = List.of(responseDto);

		when(orderUsecase.findAllOrders(any(), any(), any(), any())).thenReturn(orders);
		when(orderDtoMapper.mapToOrderResponseList(orders)).thenReturn(dtoList);

		ResponseEntity<List<OrderResponseDto>> response =
				orderController.findAllOrders(1L, LocalDateTime.now(), LocalDateTime.now(), OrderStatus.CREATED);

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertEquals(dtoList, response.getBody());
		verify(orderUsecase).findAllOrders(any(), any(), any(), any());
		verify(orderDtoMapper).mapToOrderResponseList(orders);
	}

	// ---------- GET /api/orders/{id} ----------
	@Test
	void findOrderById_shouldReturnOkResponse() {
		when(orderUsecase.findOrderById(1L)).thenReturn(order);
		when(orderDtoMapper.mapToOrderResponse(order)).thenReturn(responseDto);

		ResponseEntity<OrderResponseDto> response = orderController.findOrderById(1L);

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertEquals(responseDto, response.getBody());
		verify(orderUsecase).findOrderById(1L);
		verify(orderDtoMapper).mapToOrderResponse(order);
	}

	// ---------- PUT /api/orders/{id}/status ----------
	@Test
	void updateOrderStatus_shouldReturnUpdatedOrder() {
		Order updated = new Order();
		updated.setId(1L);
		updated.setStatus(OrderStatus.PAID);
		OrderResponseDto updatedDto = new OrderResponseDto();
		updatedDto.setId(1L);
		updatedDto.setStatus(OrderStatus.PAID);

		when(orderUsecase.updateOrderStatus(1L, OrderStatus.PAID)).thenReturn(updated);
		when(orderDtoMapper.mapToOrderResponse(updated)).thenReturn(updatedDto);

		ResponseEntity<OrderResponseDto> response = orderController.updateOrderStatus(1L, OrderStatus.PAID);

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertEquals(OrderStatus.PAID, response.getBody().getStatus());
		verify(orderUsecase).updateOrderStatus(1L, OrderStatus.PAID);
		verify(orderDtoMapper).mapToOrderResponse(updated);
	}
}
