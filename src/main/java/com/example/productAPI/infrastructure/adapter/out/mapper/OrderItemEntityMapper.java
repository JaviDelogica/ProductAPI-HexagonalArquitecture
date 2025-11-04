package com.example.productAPI.infrastructure.adapter.out.mapper;

import com.example.productAPI.domain.model.OrderItem;
import com.example.productAPI.infrastructure.adapter.out.entity.OrderItemEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface OrderItemEntityMapper {

	@Mapping(source = "orderEntity.id", target = "orderId")
	@Mapping(source = "productEntity.id", target = "productId")
	@Mapping(source = "productEntity.name", target = "productName")
	OrderItem mapToOrderItem(OrderItemEntity orderItemEntity);

	@Mapping(source = "orderId", target = "orderEntity.id")
	@Mapping(source = "productId", target = "productEntity.id")
	OrderItemEntity mapToOrderItemEntity(OrderItem orderItem);
}

