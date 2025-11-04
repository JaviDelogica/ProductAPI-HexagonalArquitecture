package com.example.productAPI.domain.model;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Product {
	private Long id;
	private String sku;
	private String name;
	private String description;
	private BigDecimal price;
	private Integer stock;
	private boolean active;
	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;
}
