package com.example.productAPI.infrastructure.adapter.in.rest.dto.orderItem;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class OrderItemResponseDto {
	private Long id;
	private Long orderId;
	private Long productId;
	private String productName;
	private Integer quantity;
	private BigDecimal unitPrice;
}
