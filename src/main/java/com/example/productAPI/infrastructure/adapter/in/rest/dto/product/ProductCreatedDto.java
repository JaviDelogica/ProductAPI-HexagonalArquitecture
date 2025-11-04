package com.example.productAPI.infrastructure.adapter.in.rest.dto.product;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductCreatedDto {
	@NotBlank(message = "The sku must not to be null")
	@Size(max = 20)
	private String sku;
	@NotBlank(message = "The name must not to be null")
	@Size(max = 60)
	private String name;
	@NotBlank(message = "The description must not to be null")
	@Size(max = 300)
	private String description;
	@NotNull(message = "The price product must not to be null")
	@DecimalMin(value = "0.0", inclusive = true)
	private BigDecimal price;
	@NotNull(message = "The stock must not to be null")
	@Min(value = 0)
	private Integer stock;
}
