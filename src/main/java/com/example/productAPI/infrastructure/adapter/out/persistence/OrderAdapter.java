package com.example.productAPI.infrastructure.adapter.out.persistence;

import com.example.productAPI.application.port.repository.OrderRepositoryPort;
import com.example.productAPI.domain.model.Order;
import com.example.productAPI.domain.model.OrderStatus;
import com.example.productAPI.infrastructure.adapter.out.entity.OrderEntity;
import com.example.productAPI.infrastructure.adapter.out.mapper.OrderEntityMapper;
import com.example.productAPI.infrastructure.repository.jpa.OrderJpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class OrderAdapter implements OrderRepositoryPort {

	private final OrderJpaRepository orderJpaRepository;
	private final OrderEntityMapper orderEntityMapper;

	public OrderAdapter(OrderJpaRepository orderJpaRepository, OrderEntityMapper orderEntityMapper) {
		this.orderJpaRepository = orderJpaRepository;
		this.orderEntityMapper = orderEntityMapper;
	}

	@Override
	public Order createOrder(Order order) {
		OrderEntity orderEntity = orderEntityMapper.mapToOrderEntity(order);
		if (orderEntity.getItems() != null) {
			orderEntity.getItems().forEach(item -> item.setOrderEntity(orderEntity));
		}
		return orderEntityMapper.mapToOrder(orderJpaRepository.save(orderEntity));
	}

	@Override
	public List<Order> findAll() {
		return orderEntityMapper.mapToOrderList(orderJpaRepository.findAll());
	}

	@Override
	public List<Order> findOrdersByFilters(Long customerId, LocalDateTime fromDate, LocalDateTime toDate, OrderStatus status) {
		List<OrderEntity> orderEntityList = orderJpaRepository.findOrdersByFilters(customerId, fromDate, toDate, status);
		return orderEntityMapper.mapToOrderList(orderEntityList);
	}

	@Override
	public Optional<Order> findOrderById(Long id) {
		Optional<OrderEntity> orderEntity = orderJpaRepository.findById(id);
		return orderEntity.map(orderEntityMapper::mapToOrder);
	}

	@Override
	public Order updateOrder(Order order) {
		OrderEntity orderEntity = orderEntityMapper.mapToOrderEntity(order);
		return orderEntityMapper.mapToOrder(orderJpaRepository.save(orderEntity));
	}

}
