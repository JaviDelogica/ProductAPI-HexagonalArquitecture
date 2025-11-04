package com.example.productAPI.domain.model;

import com.example.productAPI.domain.exception.AddressAlreadyRegisteredException;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Customer {
	private Long id;
	private String fullName;
	private String email;
	private String phone;
	private List<Address> addresses;
	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;

	public void addAddress(Address address) {
		address.setCustomer(this);
		if (addresses.contains(address))
			throw new AddressAlreadyRegisteredException(
					"/api/customers/" + id + "/addresses",
					"The address ["+address.getLine1() + " " + address.getLine2()+"] is registered",
					Map.of("field", "CUSTOMER ID: " + id,
							"message", "The address is already registered to " + fullName)
			);
		if (address.isDefault()) {
			for (Address a : this.addresses)
				a.setDefault(a.getId().equals(address.getId()));
		}
		this.addresses.add(address);
	}

}
