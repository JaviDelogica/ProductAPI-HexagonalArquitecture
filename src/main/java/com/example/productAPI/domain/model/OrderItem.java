package com.example.productAPI.domain.model;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class OrderItem {
	private Long id;
	private Long orderId;
	private Long productId;
	private String productName;
	private Integer quantity;
	private BigDecimal unitPrice;
}
