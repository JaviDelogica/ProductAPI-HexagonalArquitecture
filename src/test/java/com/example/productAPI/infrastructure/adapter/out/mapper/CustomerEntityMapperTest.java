package com.example.productAPI.infrastructure.adapter.out.mapper;

import com.example.productAPI.domain.model.Address;
import com.example.productAPI.domain.model.Customer;
import com.example.productAPI.infrastructure.adapter.out.entity.AddressEntity;
import com.example.productAPI.infrastructure.adapter.out.entity.CustomerEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = {
		CustomerEntityMapperImpl.class,
		AddressEntityMapperImpl.class
})
class CustomerEntityMapperTest {

	@Autowired
	private CustomerEntityMapper mapper;

	// ---------- mapToCustomer ----------
	@Test
	void mapToCustomer_whenEntityIsNull_thenReturnNull() {
		assertNull(mapper.mapToCustomer(null));
	}

	@Test
	void mapToCustomer_whenValidEntity_thenMapAllFields() {
		AddressEntity addr1 = new AddressEntity();
		addr1.setId(10L);
		addr1.setLine1("Street 1");
		addr1.setCity("City");
		addr1.setCountry("Country");
		addr1.setDefault(true);

		CustomerEntity entity = new CustomerEntity();
		entity.setId(1L);
		entity.setFullName("John Doe");
		entity.setEmail("john@example.com");
		entity.setPhone("12345");
		entity.setCreatedAt(LocalDateTime.now());
		entity.setUpdatedAt(LocalDateTime.now());
		entity.setAddressEntities(List.of(addr1));

		Customer result = mapper.mapToCustomer(entity);

		assertNotNull(result);
		assertEquals(1L, result.getId());
		assertEquals("John Doe", result.getFullName());
		assertEquals("john@example.com", result.getEmail());
		assertEquals("12345", result.getPhone());
		assertNotNull(result.getAddresses());
		assertEquals(1, result.getAddresses().size());
		assertEquals("Street 1", result.getAddresses().get(0).getLine1());
		assertTrue(result.getAddresses().get(0).isDefault());
	}

	@Test
	void mapToCustomer_whenEmptyAddressList_thenMapEmptyList() {
		CustomerEntity entity = new CustomerEntity();
		entity.setId(2L);
		entity.setAddressEntities(new ArrayList<>());

		Customer result = mapper.mapToCustomer(entity);

		assertNotNull(result);
		assertNotNull(result.getAddresses());
		assertTrue(result.getAddresses().isEmpty());
	}

	// ---------- mapToCustomerEntity ----------
	@Test
	void mapToCustomerEntity_whenCustomerIsNull_thenReturnNull() {
		assertNull(mapper.mapToCustomerEntity(null));
	}

	@Test
	void mapToCustomerEntity_whenValidCustomer_thenMapAllFieldsAndLinkAddresses() {
		Address address = new Address();
		address.setId(100L);
		address.setLine1("Fake St");
		address.setCity("Town");
		address.setCountry("Nowhere");
		address.setDefault(true);

		Customer customer = new Customer();
		customer.setId(5L);
		customer.setFullName("Alice");
		customer.setEmail("alice@mail.com");
		customer.setPhone("9999");
		customer.setCreatedAt(LocalDateTime.now());
		customer.setUpdatedAt(LocalDateTime.now());
		customer.setAddresses(new ArrayList<>(List.of(address)));

		CustomerEntity entity = mapper.mapToCustomerEntity(customer);

		assertNotNull(entity);
		assertEquals(5L, entity.getId());
		assertEquals("Alice", entity.getFullName());
		assertEquals("alice@mail.com", entity.getEmail());
		assertEquals("9999", entity.getPhone());
		assertNotNull(entity.getAddressEntities());
		assertEquals(1, entity.getAddressEntities().size());
		assertEquals("Fake St", entity.getAddressEntities().get(0).getLine1());
		assertEquals(entity, entity.getAddressEntities().get(0).getCustomerEntity());
	}

	@Test
	void mapToCustomerEntity_whenAddressesNull_thenSkipLinkAddresses() {
		Customer customer = new Customer();
		customer.setId(10L);
		customer.setFullName("Bob");
		customer.setAddresses(null);

		CustomerEntity result = mapper.mapToCustomerEntity(customer);

		assertNotNull(result);
		assertEquals("Bob", result.getFullName());
		assertNull(result.getAddressEntities());
	}

	@Test
	void mapToCustomerEntity_whenAddressesEmpty_thenStillCallsLinkAddresses() {
		Customer customer = new Customer();
		customer.setId(20L);
		customer.setAddresses(new ArrayList<>());

		CustomerEntity result = mapper.mapToCustomerEntity(customer);

		assertNotNull(result);
		assertNotNull(result.getAddressEntities());
		assertTrue(result.getAddressEntities().isEmpty());
	}

	// ---------- mapToCustomerList ----------
	@Test
	void mapToCustomerList_whenNull_thenReturnNull() {
		assertNull(mapper.mapToCustomerList(null));
	}

	@Test
	void mapToCustomerList_whenEmpty_thenReturnEmptyList() {
		List<Customer> result = mapper.mapToCustomerList(List.of());
		assertNotNull(result);
		assertTrue(result.isEmpty());
	}

	@Test
	void mapToCustomerList_whenHasElements_thenMapEachOne() {
		CustomerEntity e1 = new CustomerEntity();
		e1.setId(1L);
		e1.setFullName("C1");
		CustomerEntity e2 = new CustomerEntity();
		e2.setId(2L);
		e2.setFullName("C2");

		List<Customer> result = mapper.mapToCustomerList(List.of(e1, e2));

		assertEquals(2, result.size());
		assertEquals("C1", result.get(0).getFullName());
		assertEquals("C2", result.get(1).getFullName());
	}

	// ---------- linkAddresses ----------
	@Test
	void linkAddresses_whenAddressEntitiesExist_thenSetBackReference() {
		CustomerEntity entity = new CustomerEntity();
		AddressEntity a1 = new AddressEntity();
		a1.setId(1L);
		AddressEntity a2 = new AddressEntity();
		a2.setId(2L);
		entity.setAddressEntities(List.of(a1, a2));

		mapper.linkAddresses(entity);

		assertEquals(entity, a1.getCustomerEntity());
		assertEquals(entity, a2.getCustomerEntity());
	}

	@Test
	void linkAddresses_whenAddressEntitiesNull_thenDoNothing() {
		CustomerEntity entity = new CustomerEntity();
		entity.setAddressEntities(null);

		mapper.linkAddresses(entity);

		assertNull(entity.getAddressEntities());
	}
}
