package com.example.productAPI.infrastructure.adapter.in.rest.dto.address;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AddressCreatedDto {
	@NotBlank
	@Size(max = 50)
	private String line1;
	@Size(max = 50)
	private String line2;
	@NotBlank
	@Size(max = 50)
	private String city;
	@NotBlank
	@Size(max = 10)
	private String postalCode;
	@NotBlank
	@Size(max = 50)
	private String country;
	@NotNull
	@JsonProperty("default")
	private boolean isDefault;
}
