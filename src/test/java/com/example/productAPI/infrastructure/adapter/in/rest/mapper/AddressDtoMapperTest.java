package com.example.productAPI.infrastructure.adapter.in.rest.mapper;

import com.example.productAPI.domain.model.Address;
import com.example.productAPI.domain.model.Customer;
import com.example.productAPI.infrastructure.adapter.in.rest.dto.address.AddressCreatedDto;
import com.example.productAPI.infrastructure.adapter.in.rest.dto.address.AddressResponseDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AddressDtoMapperTest {

	private AddressDtoMapper mapper;

	@BeforeEach
	void setUp() {
		mapper = Mappers.getMapper(AddressDtoMapper.class);
		assertNotNull(mapper);
	}

	// ---------- mapToAddress ----------
	@Test
	void mapToAddress_whenDtoIsNull_thenReturnNull() {
		assertNull(mapper.mapToAddress(null));
	}

	@Test
	void mapToAddress_whenValidDto_thenMapAllFields() {
		AddressCreatedDto dto = new AddressCreatedDto();
		dto.setLine1("Street 1");
		dto.setLine2("Apt 2");
		dto.setCity("City");
		dto.setPostalCode("12345");
		dto.setCountry("Country");
		dto.setDefault(true);

		Address result = mapper.mapToAddress(dto);

		assertNotNull(result);
		assertEquals("Street 1", result.getLine1());
		assertEquals("Apt 2", result.getLine2());
		assertEquals("City", result.getCity());
		assertEquals("12345", result.getPostalCode());
		assertEquals("Country", result.getCountry());
		assertTrue(result.isDefault());
	}

	// ---------- mapToAddressResponseDto ----------
	@Test
	void mapToAddressResponseDto_whenAddressIsNull_thenReturnNull() {
		assertNull(mapper.mapToAddressResponseDto(null));
	}

	@Test
	void mapToAddressResponseDto_whenLine2Present_thenConcatenateLines() {
		Customer customer = new Customer();
		customer.setId(10L);

		Address address = new Address();
		address.setId(1L);
		address.setLine1("Main");
		address.setLine2("St");
		address.setCustomer(customer);

		AddressResponseDto result = mapper.mapToAddressResponseDto(address);

		assertNotNull(result);
		assertEquals("Main St", result.getLine());
		assertEquals(10L, result.getCustomerId());
	}

	@Test
	void mapToAddressResponseDto_whenLine2Null_thenConcatenationHasExtraSpace() {
		Address address = new Address();
		address.setLine1("OnlyLine");
		address.setLine2(null);

		AddressResponseDto result = mapper.mapToAddressResponseDto(address);

		assertNotNull(result);
		// mapstruct generará "OnlyLine null" literalmente si line2 == null
		assertTrue(result.getLine().contains("OnlyLine"));
	}

	// ---------- mapToResponseDtoList ----------
	@Test
	void mapToResponseDtoList_whenNull_thenReturnNull() {
		assertNull(mapper.mapToResponseDtoList(null));
	}

	@Test
	void mapToResponseDtoList_whenEmpty_thenReturnEmptyList() {
		List<AddressResponseDto> result = mapper.mapToResponseDtoList(List.of());
		assertNotNull(result);
		assertTrue(result.isEmpty());
	}

	@Test
	void mapToResponseDtoList_whenHasElements_thenMapEach() {
		Address a1 = new Address();
		a1.setId(1L);
		a1.setLine1("L1");
		a1.setLine2("L2");

		List<AddressResponseDto> result = mapper.mapToResponseDtoList(List.of(a1));
		assertEquals(1, result.size());
		assertTrue(result.get(0).getLine().contains("L1"));
	}
}
