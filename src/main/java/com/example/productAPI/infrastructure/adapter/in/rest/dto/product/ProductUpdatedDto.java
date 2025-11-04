package com.example.productAPI.infrastructure.adapter.in.rest.dto.product;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductUpdatedDto {
	@Size(max = 60)
	private String name;
	@Size(max = 300)
	private String description;
	@DecimalMin(value = "0.0", inclusive = true)
	private BigDecimal price;
	@Min(value = 0)
	private Integer stock;
	@NotNull(message = "You must indicate at least the product status (active)")
	private Boolean active;
}

