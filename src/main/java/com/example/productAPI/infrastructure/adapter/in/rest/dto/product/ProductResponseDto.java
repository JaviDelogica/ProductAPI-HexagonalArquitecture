package com.example.productAPI.infrastructure.adapter.in.rest.dto.product;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class ProductResponseDto {
	private Long id;
	private String sku;
	private String name;
	private String description;
	private BigDecimal price;
	private Integer stock;
	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;
}
