package com.example.productAPI.infrastructure.adapter.in.rest.mapper;

import com.example.productAPI.domain.model.OrderItem;
import com.example.productAPI.infrastructure.adapter.in.rest.dto.orderItem.OrderItemCreatedDto;
import com.example.productAPI.infrastructure.adapter.in.rest.dto.orderItem.OrderItemResponseDto;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface OrderItemDtoMapper {

	OrderItem mapToOrderItem(OrderItemCreatedDto orderItemCreatedDto);

	OrderItemResponseDto mapToOrderResponseDto(OrderItem orderItem);
}
