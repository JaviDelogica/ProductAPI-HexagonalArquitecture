package com.example.productAPI.infrastructure.adapter.out.mapper;

import com.example.productAPI.domain.model.Address;
import com.example.productAPI.domain.model.Customer;
import com.example.productAPI.infrastructure.adapter.out.entity.AddressEntity;
import com.example.productAPI.infrastructure.adapter.out.entity.CustomerEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = { AddressEntityMapperImpl.class })
class AddressEntityMapperTest {

	@Autowired
	private AddressEntityMapper mapper;

	// ---------- mapToAddress ----------
	@Test
	void mapToAddress_whenEntityIsNull_thenReturnNull() {
		assertNull(mapper.mapToAddress(null));
	}

	@Test
	void mapToAddress_whenCustomerEntityPresent_thenMapAllFields() {
		CustomerEntity ce = new CustomerEntity();
		ce.setId(100L);

		AddressEntity entity = new AddressEntity();
		entity.setId(1L);
		entity.setCustomerEntity(ce);
		entity.setLine1("Line1");
		entity.setLine2("Line2");
		entity.setCity("City");
		entity.setPostalCode("12345");
		entity.setCountry("Country");
		entity.setDefault(true);

		Address address = mapper.mapToAddress(entity);

		assertNotNull(address);
		assertEquals(1L, address.getId());
		assertNotNull(address.getCustomer());
		assertEquals(100L, address.getCustomer().getId());
		assertEquals("Line1", address.getLine1());
		assertEquals("Line2", address.getLine2());
		assertEquals("City", address.getCity());
		assertEquals("12345", address.getPostalCode());
		assertEquals("Country", address.getCountry());
		assertTrue(address.isDefault());
	}

	@Test
	void mapToAddress_whenCustomerEntityIsNull_thenCustomerIsNull() {
		AddressEntity entity = new AddressEntity();
		entity.setId(2L);
		entity.setCustomerEntity(null);
		entity.setDefault(false);

		Address result = mapper.mapToAddress(entity);

		assertNotNull(result);
		assertEquals(2L, result.getId());
		assertNull(result.getCustomer());
		assertFalse(result.isDefault());
	}

	// ---------- mapToAddressEntity ----------
	@Test
	void mapToAddressEntity_whenAddressIsNull_thenReturnNull() {
		assertNull(mapper.mapToAddressEntity(null));
	}

	@Test
	void mapToAddressEntity_whenCustomerPresent_thenMapAllFields() {
		Customer c = new Customer();
		c.setId(200L);

		Address address = new Address();
		address.setId(3L);
		address.setCustomer(c);
		address.setLine1("Main St");
		address.setLine2("Apt 2");
		address.setCity("Town");
		address.setPostalCode("6789");
		address.setCountry("Country");
		address.setDefault(true);

		AddressEntity result = mapper.mapToAddressEntity(address);

		assertNotNull(result);
		assertEquals(3L, result.getId());
		assertEquals("Main St", result.getLine1());
		assertEquals("Apt 2", result.getLine2());
		assertEquals("Town", result.getCity());
		assertEquals("6789", result.getPostalCode());
		assertEquals("Country", result.getCountry());
		assertTrue(result.isDefault());
		assertNotNull(result.getCustomerEntity());
		assertEquals(200L, result.getCustomerEntity().getId());
	}

	@Test
	void mapToAddressEntity_whenCustomerIsNull_thenCustomerEntityIsNull() {
		Address address = new Address();
		address.setId(4L);
		address.setCustomer(null);
		address.setDefault(false);

		AddressEntity result = mapper.mapToAddressEntity(address);

		assertNotNull(result);
		assertEquals(4L, result.getId());
		assertNull(result.getCustomerEntity());
		assertFalse(result.isDefault());
	}

	// ---------- mapToAddressList ----------
	@Test
	void mapToAddressList_whenNull_thenReturnNull() {
		assertNull(mapper.mapToAddressList(null));
	}

	@Test
	void mapToAddressList_whenEmpty_thenReturnEmptyList() {
		List<Address> result = mapper.mapToAddressList(List.of());
		assertNotNull(result);
		assertTrue(result.isEmpty());
	}

	@Test
	void mapToAddressList_whenHasElements_thenMapEachOne() {
		AddressEntity e1 = new AddressEntity();
		e1.setId(10L);
		e1.setLine1("Calle 1");
		AddressEntity e2 = new AddressEntity();
		e2.setId(11L);
		e2.setLine1("Calle 2");

		List<Address> result = mapper.mapToAddressList(List.of(e1, e2));

		assertEquals(2, result.size());
		assertEquals(10L, result.get(0).getId());
		assertEquals("Calle 1", result.get(0).getLine1());
		assertEquals(11L, result.get(1).getId());
		assertEquals("Calle 2", result.get(1).getLine1());
	}
}
