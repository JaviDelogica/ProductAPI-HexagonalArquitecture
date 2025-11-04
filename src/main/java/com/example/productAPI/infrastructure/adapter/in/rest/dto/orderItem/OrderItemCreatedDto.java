package com.example.productAPI.infrastructure.adapter.in.rest.dto.orderItem;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemCreatedDto {
	private Long productId;
	private Integer quantity;
}
