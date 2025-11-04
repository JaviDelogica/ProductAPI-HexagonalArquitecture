package com.example.productAPI.infrastructure.adapter.in.rest.controller;

import com.example.productAPI.application.port.usecase.OrderUsecase;
import com.example.productAPI.domain.model.Order;
import com.example.productAPI.domain.model.OrderStatus;
import com.example.productAPI.infrastructure.adapter.in.rest.dto.order.OrderCreatedDto;
import com.example.productAPI.infrastructure.adapter.in.rest.dto.order.OrderResponseDto;
import com.example.productAPI.infrastructure.adapter.in.rest.mapper.OrderDtoMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/orders")
public class OrderController {

	private final OrderUsecase orderUsecase;
	private final OrderDtoMapper orderDtoMapper;

	public OrderController(OrderUsecase orderUsecase, OrderDtoMapper orderDtoMapper) {
		this.orderUsecase = orderUsecase;
		this.orderDtoMapper = orderDtoMapper;
	}

	@PostMapping
	public ResponseEntity<OrderResponseDto> createOrder(@RequestBody OrderCreatedDto body)
	{
		log.debug("Request POST /api/orders with body: {}", body);
		Order order = orderDtoMapper.mapToOrder(body);
		OrderResponseDto response = orderDtoMapper.mapToOrderResponse(orderUsecase.createOrder(order));
		log.info("Order created with id: {}", response.getId());
		return ResponseEntity.ok(response);
	}

	@GetMapping
	public ResponseEntity<List<OrderResponseDto>> findAllOrders(
			@RequestParam(required = false) Long customerId,
			@RequestParam(required = false) LocalDateTime fromDate,
			@RequestParam(required = false) LocalDateTime toDate,
			@RequestParam(required = false) OrderStatus status)
	{
		log.debug("Request GET /api/orders with filters - customerId: {}, fromDate: {}, toDate: {}, status: {}", customerId, fromDate, toDate, status);
		List<Order> orderList = orderUsecase.findAllOrders(customerId, fromDate, toDate, status);
		List<OrderResponseDto> response = orderDtoMapper.mapToOrderResponseList(orderList);
		log.info("Found {} orders matching filters", response.size());
		return ResponseEntity.ok(response);
	}

	@GetMapping("/{id}")
	public ResponseEntity<OrderResponseDto> findOrderById(@PathVariable Long id) {
		log.debug("Request GET /api/orders/{} ", id);
		Order order = orderUsecase.findOrderById(id);
		OrderResponseDto response = orderDtoMapper.mapToOrderResponse(order);
		log.info("Found order with id: {}", response.getId());
		return ResponseEntity.ok(response);
	}

	@PutMapping("/{id}/status")
	public ResponseEntity<OrderResponseDto> updateOrderStatus(@PathVariable Long id, @RequestParam OrderStatus status) {
		log.debug("Request PUT /api/orders/{}/status with status: {}", id, status);
		Order order = orderUsecase.updateOrderStatus(id, status);
		OrderResponseDto response = orderDtoMapper.mapToOrderResponse(order);
		log.info("Updated order id: {} to status: {}", response.getId(), response.getStatus());
		return ResponseEntity.ok(response);
	}

}
