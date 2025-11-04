package com.example.productAPI.infrastructure.adapter.in.rest.dto.address;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class AddressResponseDto {
	private Long id;
	private Long customerId;
	private String line;
	private String city;
	private String postalCode;
	private String country;
	private boolean isDefault;
}
