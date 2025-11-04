package com.example.productAPI.infrastructure.adapter.in.rest.mapper;

import com.example.productAPI.domain.model.Order;
import com.example.productAPI.infrastructure.adapter.in.rest.dto.order.OrderCreatedDto;
import com.example.productAPI.infrastructure.adapter.in.rest.dto.order.OrderResponseDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring", uses = OrderItemDtoMapper.class)
public interface OrderDtoMapper {

	@Mapping(source = "lines", target = "items")
	Order mapToOrder(OrderCreatedDto orderCreatedDto);

	OrderResponseDto mapToOrderResponse(Order created);

	List<OrderResponseDto> mapToOrderResponseList(List<Order> orderList);
}
