package com.example.productAPI.application.port.repository;

import com.example.productAPI.domain.model.Order;
import com.example.productAPI.domain.model.OrderStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface OrderRepositoryPort {

	Order createOrder(Order order);
	List<Order> findAll();
	List<Order> findOrdersByFilters(Long customerId, LocalDateTime fromDate, LocalDateTime toDate, OrderStatus status);
	Optional<Order> findOrderById(Long id);
	Order updateOrder(Order order);
}
