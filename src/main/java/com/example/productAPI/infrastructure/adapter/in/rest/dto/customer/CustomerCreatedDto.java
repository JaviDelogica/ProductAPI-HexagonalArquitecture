package com.example.productAPI.infrastructure.adapter.in.rest.dto.customer;

import com.example.productAPI.domain.model.Address;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CustomerCreatedDto {
	@NotBlank(message = "Fullname must not to be null")
	@Size(max = 30)
	private String fullName;
	@NotBlank(message = "The email must not to be null")
	@Size(max = 50)
	@Email(message = "Email format incorrect")
	private String email;
	@NotBlank(message = "The phone must not to be null")
	@Size(max = 20)
	private String phone;
	private List<Address> addresses = new ArrayList<>();
}
