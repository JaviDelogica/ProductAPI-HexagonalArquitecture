package com.example.productAPI.infrastructure.adapter.in.rest.controller;

import com.example.productAPI.application.port.usecase.CustomerUsecase;
import com.example.productAPI.domain.model.Address;
import com.example.productAPI.domain.model.Customer;
import com.example.productAPI.infrastructure.adapter.in.rest.dto.address.AddressCreatedDto;
import com.example.productAPI.infrastructure.adapter.in.rest.dto.customer.CustomerCreatedDto;
import com.example.productAPI.infrastructure.adapter.in.rest.dto.customer.CustomerResponseDto;
import com.example.productAPI.infrastructure.adapter.in.rest.dto.customer.CustomerUpdatedDto;
import com.example.productAPI.infrastructure.adapter.in.rest.mapper.AddressDtoMapper;
import com.example.productAPI.infrastructure.adapter.in.rest.mapper.CustomerDtoMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerControllerTest {

	@Mock
	private CustomerDtoMapper customerDtoMapper;
	@Mock
	private CustomerUsecase customerUsecase;
	@Mock
	private AddressDtoMapper addressDtoMapper;

	@InjectMocks
	private CustomerController customerController;

	private Customer customer;
	private CustomerResponseDto responseDto;

	@BeforeEach
	void setup() {
		customer = new Customer();
		customer.setId(1L);
		customer.setEmail("test@example.com");
		customer.setFullName("Test User");

		responseDto = new CustomerResponseDto();
		responseDto.setId(1L);
		responseDto.setEmail("test@example.com");
		responseDto.setFullName("Test User");
	}

	// ---------- POST /api/customers ----------
	@Test
	void createCustomer_shouldReturnCreatedResponse() {
		CustomerCreatedDto createdDto = new CustomerCreatedDto();
		when(customerDtoMapper.mapToCustomer(createdDto)).thenReturn(customer);
		when(customerUsecase.createCustomer(customer)).thenReturn(customer);
		when(customerDtoMapper.mapToCustomerResponseDto(customer)).thenReturn(responseDto);

		ResponseEntity<CustomerResponseDto> response = customerController.createCustomer(createdDto);

		assertEquals(HttpStatus.CREATED, response.getStatusCode());
		assertEquals(responseDto, response.getBody());
		verify(customerUsecase).createCustomer(customer);
	}

	// ---------- GET /api/customers ----------
	@Test
	void findCustomers_shouldReturnPagedResponse() {
		Page<Customer> customersPage = new PageImpl<>(List.of(customer));
		Page<CustomerResponseDto> mappedPage = new PageImpl<>(List.of(responseDto));

		when(customerUsecase.findAllCustomers(eq("test"), any())).thenReturn(customersPage);
		when(customerDtoMapper.mapToCustomerResponseDto(any())).thenReturn(responseDto);

		ResponseEntity<Page<CustomerResponseDto>> response =
				customerController.findCustomers("test", PageRequest.of(0, 10));

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertEquals(mappedPage.getContent().get(0).getEmail(), response.getBody().getContent().get(0).getEmail());
		verify(customerUsecase).findAllCustomers(eq("test"), any());
	}

	// ---------- GET /api/customers/{id} ----------
	@Test
	void findCustomerById_shouldReturnCustomer() {
		when(customerUsecase.findCustomerById(1L)).thenReturn(customer);
		when(customerDtoMapper.mapToCustomerResponseDto(customer)).thenReturn(responseDto);

		ResponseEntity<CustomerResponseDto> response = customerController.findCustomerById(1L);

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertEquals(responseDto, response.getBody());
		verify(customerUsecase).findCustomerById(1L);
	}

	// ---------- PUT /api/customers/{id} ----------
	@Test
	void updateCustomer_shouldReturnUpdatedCustomer() {
		CustomerUpdatedDto updatedDto = new CustomerUpdatedDto();
		Customer updated = new Customer();
		updated.setId(1L);
		updated.setFullName("Updated User");
		CustomerResponseDto updatedResponse = new CustomerResponseDto();
		updatedResponse.setFullName("Updated User");

		when(customerDtoMapper.mapToCustomer(updatedDto)).thenReturn(updated);
		when(customerUsecase.updateCustomer(1L, updated)).thenReturn(updated);
		when(customerDtoMapper.mapToCustomerResponseDto(updated)).thenReturn(updatedResponse);

		ResponseEntity<CustomerResponseDto> response = customerController.updateCustomer(1L, updatedDto);

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertEquals("Updated User", response.getBody().getFullName());
		verify(customerUsecase).updateCustomer(1L, updated);
	}

	// ---------- DELETE /api/customers/{id} ----------
	@Test
	void deleteCustomer_shouldReturnNoContent() {
		doNothing().when(customerUsecase).deleteCustomer(1L);

		ResponseEntity<Void> response = customerController.deleteCustomer(1L);

		assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
		verify(customerUsecase).deleteCustomer(1L);
	}

	// ---------- POST /api/customers/{id}/addresses ----------
	@Test
	void createAddressToCustomer_shouldReturnCustomerResponse() {
		AddressCreatedDto dto = new AddressCreatedDto();
		Address address = new Address();

		when(addressDtoMapper.mapToAddress(dto)).thenReturn(address);
		when(customerUsecase.createAddressCustomer(1L, address)).thenReturn(customer);
		when(customerDtoMapper.mapToCustomerResponseDto(customer)).thenReturn(responseDto);

		ResponseEntity<CustomerResponseDto> response = customerController.createAddressToCustomer(1L, dto);

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertEquals(responseDto, response.getBody());
		verify(customerUsecase).createAddressCustomer(1L, address);
	}

	// ---------- PUT /api/customers/{id}/addresses/{addressId}/default ----------
	@Test
	void updateDefaultAddress_shouldReturnCustomerResponse() {
		when(customerUsecase.updateDefaultAddress(1L, 2L)).thenReturn(customer);
		when(customerDtoMapper.mapToCustomerResponseDto(customer)).thenReturn(responseDto);

		ResponseEntity<CustomerResponseDto> response = customerController.updateDefaultAddress(1L, 2L);

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertEquals(responseDto, response.getBody());
		verify(customerUsecase).updateDefaultAddress(1L, 2L);
	}
}
