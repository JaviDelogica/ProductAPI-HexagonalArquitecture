package com.example.productAPI.application.port.usecase;

import com.example.productAPI.domain.model.Order;
import com.example.productAPI.domain.model.OrderStatus;

import java.time.LocalDateTime;
import java.util.List;

public interface OrderUsecase {

	Order createOrder(Order order);
	List<Order> findAllOrders(Long customerId, LocalDateTime fromDate, LocalDateTime toDate, OrderStatus status);
	Order findOrderById(Long id);
	Order updateOrderStatus(Long id, OrderStatus newStatus);
}
