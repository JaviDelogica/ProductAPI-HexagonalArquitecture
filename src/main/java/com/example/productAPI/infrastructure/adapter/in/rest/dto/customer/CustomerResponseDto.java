package com.example.productAPI.infrastructure.adapter.in.rest.dto.customer;

import com.example.productAPI.infrastructure.adapter.in.rest.dto.address.AddressResponseDto;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class CustomerResponseDto {
	private Long id;
	private String fullName;
	private String email;
	private String phone;
	private List<AddressResponseDto> addressResponseDtoList;
	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;
}
