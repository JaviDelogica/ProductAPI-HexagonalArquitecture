package com.example.productAPI.infrastructure.adapter.in.rest.mapper;

import com.example.productAPI.domain.model.Address;
import com.example.productAPI.domain.model.Customer;
import com.example.productAPI.infrastructure.adapter.in.rest.dto.customer.CustomerCreatedDto;
import com.example.productAPI.infrastructure.adapter.in.rest.dto.customer.CustomerResponseDto;
import com.example.productAPI.infrastructure.adapter.in.rest.dto.customer.CustomerUpdatedDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = {
		CustomerDtoMapperImpl.class,
		AddressDtoMapperImpl.class
})
class CustomerDtoMapperTest {

	@Autowired
	private CustomerDtoMapper mapper;

	// ---------- mapToCustomer ----------
	@Test
	void mapToCustomer_whenCreatedDtoIsNull_thenReturnNull() {
		assertNull(mapper.mapToCustomer((CustomerCreatedDto) null));
	}

	@Test
	void mapToCustomer_whenUpdatedDtoIsNull_thenReturnNull() {
		assertNull(mapper.mapToCustomer((CustomerUpdatedDto) null));
	}

	@Test
	void mapToCustomer_whenCreatedDtoValid_thenMapFields() {
		CustomerCreatedDto dto = new CustomerCreatedDto();
		dto.setFullName("John");
		dto.setEmail("john@mail.com");
		dto.setPhone("123");

		Customer result = mapper.mapToCustomer(dto);

		assertNotNull(result);
		assertEquals("John", result.getFullName());
		assertEquals("john@mail.com", result.getEmail());
		assertEquals("123", result.getPhone());
	}

	@Test
	void mapToCustomer_whenUpdatedDtoValid_thenMapFields() {
		CustomerUpdatedDto dto = new CustomerUpdatedDto();
		dto.setFullName("Jane");
		dto.setEmail("jane@mail.com");
		dto.setPhone("555");

		Customer result = mapper.mapToCustomer(dto);

		assertNotNull(result);
		assertEquals("Jane", result.getFullName());
		assertEquals("jane@mail.com", result.getEmail());
		assertEquals("555", result.getPhone());
	}

	// ---------- mapToCustomerResponseDto ----------
	@Test
	void mapToCustomerResponseDto_whenCustomerIsNull_thenReturnNull() {
		assertNull(mapper.mapToCustomerResponseDto(null));
	}

	@Test
	void mapToCustomerResponseDto_whenHasAddresses_thenMapNested() {
		Address address = new Address();
		address.setId(1L);
		address.setLine1("Street 1");
		address.setLine2("Apt 2");
		address.setCity("City");

		Customer customer = new Customer();
		customer.setId(10L);
		customer.setFullName("Client");
		customer.setEmail("client@mail.com");
		customer.setPhone("999");
		customer.setAddresses(List.of(address));

		CustomerResponseDto result = mapper.mapToCustomerResponseDto(customer);

		assertNotNull(result);
		assertEquals("Client", result.getFullName());
		assertEquals("client@mail.com", result.getEmail());
		assertEquals("999", result.getPhone());
		assertNotNull(result.getAddressResponseDtoList());
		assertEquals(1, result.getAddressResponseDtoList().size());
		assertTrue(result.getAddressResponseDtoList().get(0).getLine().contains("Street 1"));
	}

	// ---------- mapToCustomerResponseDtoList ----------
	@Test
	void mapToCustomerResponseDtoList_whenNull_thenReturnNull() {
		assertNull(mapper.mapToCustomerResponseDtoList(null));
	}

	@Test
	void mapToCustomerResponseDtoList_whenEmpty_thenReturnEmptyList() {
		List<CustomerResponseDto> result = mapper.mapToCustomerResponseDtoList(List.of());
		assertNotNull(result);
		assertTrue(result.isEmpty());
	}

	@Test
	void mapToCustomerResponseDtoList_whenHasElements_thenMapEach() {
		Customer c1 = new Customer();
		c1.setId(1L);
		c1.setFullName("Pepe");
		c1.setEmail("pepe@mail.com");

		Customer c2 = new Customer();
		c2.setId(2L);
		c2.setFullName("Maria");
		c2.setEmail("maria@mail.com");

		List<CustomerResponseDto> result = mapper.mapToCustomerResponseDtoList(List.of(c1, c2));

		assertEquals(2, result.size());
		assertEquals("Pepe", result.get(0).getFullName());
		assertEquals("Maria", result.get(1).getFullName());
	}
}
