package com.example.productAPI.infrastructure.adapter.in.rest.dto.customer;

import com.example.productAPI.domain.model.Address;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CustomerUpdatedDto {
	@Size(max = 30)
	private String fullName;
	@Size(max = 50)
	private String email;
	@Size(max = 20)
	private String phone;
	private List<Address> addresses;
}
