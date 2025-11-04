package com.example.productAPI.infrastructure.adapter.in.rest.dto.order;

import com.example.productAPI.infrastructure.adapter.in.rest.dto.orderItem.OrderItemCreatedDto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderCreatedDto {
	private Long customerId;
	private Long addressId;
	private List<OrderItemCreatedDto> lines;
}
