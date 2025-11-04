package com.example.productAPI.infrastructure.adapter.out.mapper;

import com.example.productAPI.domain.model.Order;
import com.example.productAPI.infrastructure.adapter.out.entity.OrderEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring", uses = OrderItemEntityMapper.class)
public interface OrderEntityMapper {

	@Mapping(source = "customerEntity.id", target = "customerId")
	@Mapping(source = "customerEntity.fullName", target = "customerName")
	@Mapping(source = "shippingAddressEntity.id", target = "addressId")
	@Mapping(
			target = "addressName",
			expression = "java(orderEntity.getShippingAddressEntity().getLine1() + " +
					"(orderEntity.getShippingAddressEntity().getLine2() != null ? " +
					"' ' + orderEntity.getShippingAddressEntity().getLine2() " +
					": \"\"))"
	)
	Order mapToOrder(OrderEntity orderEntity);

	@Mapping(source = "customerId", target = "customerEntity.id")
	@Mapping(source = "addressId", target = "shippingAddressEntity.id")
	OrderEntity mapToOrderEntity(Order order);

	List<Order> mapToOrderList(List<OrderEntity> orderEntityList);
}
