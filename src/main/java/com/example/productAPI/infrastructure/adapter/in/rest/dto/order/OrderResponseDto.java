package com.example.productAPI.infrastructure.adapter.in.rest.dto.order;

import com.example.productAPI.domain.model.OrderItem;
import com.example.productAPI.domain.model.OrderStatus;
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
public class OrderResponseDto {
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
