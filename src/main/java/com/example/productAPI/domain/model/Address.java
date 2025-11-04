package com.example.productAPI.domain.model;

import lombok.*;

import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Address {
	private Long id;
	private Customer customer;
	private String line1;
	private String line2;
	private String city;
	private String postalCode;
	private String country;
	private boolean isDefault;

	@Override
	public boolean equals(Object o) {
		if (this == o) return true;
		if (o == null || getClass() != o.getClass()) return false;
		Address address = (Address) o;
		Long thisCustomerId = (customer != null) ? customer.getId() : null;
		Long otherCustomerId = (address.customer != null) ? address.customer.getId() : null;

		return Objects.equals(thisCustomerId, otherCustomerId)
				&& Objects.equals(line1, address.line1)
				&& Objects.equals(line2, address.line2)
				&& Objects.equals(city, address.city)
				&& Objects.equals(postalCode, address.postalCode)
				&& Objects.equals(country, address.country);
	}

	@Override
	public int hashCode() {
		Long customerId = (customer != null) ? customer.getId() : null;
		return Objects.hash(customerId, line1, line2, city, postalCode, country);
	}

}
