package com.example.productAPI.domain.model;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Order {
	private Long id;
	private Long customerId;
	private String customerName;
	private Long addressId;
	private String addressName;
	private LocalDateTime orderDate;
	private OrderStatus status;
	private BigDecimal total;
	private List<OrderItem> items = new ArrayList<>();
}
