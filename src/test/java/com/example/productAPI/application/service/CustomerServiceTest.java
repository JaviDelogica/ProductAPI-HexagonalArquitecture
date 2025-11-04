package com.example.productAPI.application.service;

import com.example.productAPI.application.port.repository.AddressRepositoryPort;
import com.example.productAPI.application.port.repository.CustomerRepositoryPort;
import com.example.productAPI.domain.exception.AddressNotFoundException;
import com.example.productAPI.domain.exception.CustomerExistException;
import com.example.productAPI.domain.exception.CustomerNotFoundException;
import com.example.productAPI.domain.model.Address;
import com.example.productAPI.domain.model.Customer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

	@Mock
	private CustomerRepositoryPort customerRepositoryPort;

	@Mock
	private AddressRepositoryPort addressRepositoryPort;

	@InjectMocks
	private CustomerService customerService;

	private Customer baseCustomer;
	private Address address;

	@BeforeEach
	void setup() {
		baseCustomer = new Customer();
		baseCustomer.setId(1L);
		baseCustomer.setEmail("test@example.com");
		baseCustomer.setFullName("Test User");
		baseCustomer.setAddresses(new ArrayList<>());

		address = new Address();
		address.setId(100L);
		address.setLine1("Fake Street");
	}

	// ---------- CREATE CUSTOMER ----------
	@Test
	void createCustomer_whenEmailExists_thenThrowException() {
		when(customerRepositoryPort.findCustomerByEmail(baseCustomer.getEmail()))
				.thenReturn(Optional.of(baseCustomer));

		assertThrows(CustomerExistException.class, () -> customerService.createCustomer(baseCustomer));
		verify(customerRepositoryPort, never()).createCustomer(any());
	}

	@Test
	void createCustomer_whenEmailNotExists_thenCreateSuccessfully() {
		when(customerRepositoryPort.findCustomerByEmail(baseCustomer.getEmail()))
				.thenReturn(Optional.empty());
		when(customerRepositoryPort.createCustomer(baseCustomer)).thenReturn(baseCustomer);

		Customer result = customerService.createCustomer(baseCustomer);
		assertEquals(baseCustomer, result);
		verify(customerRepositoryPort).createCustomer(baseCustomer);
	}

	// ---------- FIND ALL CUSTOMERS ----------
	@Test
	void findAllCustomers_whenEmailNull_thenReturnAll() {
		Page<Customer> mockPage = new PageImpl<>(List.of(baseCustomer));
		when(customerRepositoryPort.findAll(any())).thenReturn(mockPage);

		Page<Customer> result = customerService.findAllCustomers(null, PageRequest.of(0, 10));
		assertEquals(1, result.getTotalElements());
		verify(customerRepositoryPort).findAll(any());
	}

	@Test
	void findAllCustomers_whenEmailEmpty_thenReturnAll() {
		Page<Customer> mockPage = new PageImpl<>(List.of(baseCustomer));
		when(customerRepositoryPort.findAll(any())).thenReturn(mockPage);

		Page<Customer> result = customerService.findAllCustomers("", PageRequest.of(0, 10));
		assertEquals(1, result.getTotalElements());
		verify(customerRepositoryPort).findAll(any());
	}

	@Test
	void findAllCustomers_whenEmailProvided_thenFilter() {
		Page<Customer> mockPage = new PageImpl<>(List.of(baseCustomer));
		when(customerRepositoryPort.findByEmailContainingIgnoreCase("test", PageRequest.of(0, 10)))
				.thenReturn(mockPage);

		Page<Customer> result = customerService.findAllCustomers("test", PageRequest.of(0, 10));
		assertEquals(1, result.getTotalElements());
		verify(customerRepositoryPort).findByEmailContainingIgnoreCase("test", PageRequest.of(0, 10));
	}

	// ---------- FIND CUSTOMER BY ID ----------
	@Test
	void findCustomerById_whenFound_thenReturnCustomer() {
		when(customerRepositoryPort.findCustomerById(1L)).thenReturn(Optional.of(baseCustomer));
		Customer result = customerService.findCustomerById(1L);
		assertEquals(baseCustomer, result);
	}

	@Test
	void findCustomerById_whenNotFound_thenThrowException() {
		when(customerRepositoryPort.findCustomerById(1L)).thenReturn(Optional.empty());
		assertThrows(CustomerNotFoundException.class, () -> customerService.findCustomerById(1L));
	}

	// ---------- UPDATE CUSTOMER ----------
	@Test
	void updateCustomer_whenFound_thenUpdateAllFields() {
		Customer input = new Customer();
		input.setFullName("Updated Name");
		input.setEmail("new@example.com");
		input.setPhone("9999");
		input.setAddresses(List.of(address));

		when(customerRepositoryPort.findCustomerById(1L)).thenReturn(Optional.of(baseCustomer));
		when(customerRepositoryPort.updateCustomer(any())).thenAnswer(i -> i.getArgument(0));

		Customer result = customerService.updateCustomer(1L, input);
		assertEquals("Updated Name", result.getFullName());
		assertEquals("new@example.com", result.getEmail());
		assertEquals("9999", result.getPhone());
		assertEquals(1, result.getAddresses().size());
	}

	@Test
	void updateCustomer_whenSomeFieldsNull_thenSkipThoseUpdates() {
		Customer partial = new Customer(); // todos null -> no cambia nada
		when(customerRepositoryPort.findCustomerById(1L)).thenReturn(Optional.of(baseCustomer));
		when(customerRepositoryPort.updateCustomer(any())).thenAnswer(i -> i.getArgument(0));

		Customer result = customerService.updateCustomer(1L, partial);

		// sigue igual
		assertEquals("test@example.com", result.getEmail());
		verify(customerRepositoryPort).updateCustomer(any());
	}

	@Test
	void updateCustomer_whenNotFound_thenThrowException() {
		when(customerRepositoryPort.findCustomerById(1L)).thenReturn(Optional.empty());
		assertThrows(CustomerNotFoundException.class, () -> customerService.updateCustomer(1L, baseCustomer));
	}

	// ---------- DELETE CUSTOMER ----------
	@Test
	void deleteCustomer_whenFound_thenDelete() {
		when(customerRepositoryPort.findCustomerById(1L)).thenReturn(Optional.of(baseCustomer));
		doNothing().when(customerRepositoryPort).deleteCustomer(baseCustomer);

		customerService.deleteCustomer(1L);
		verify(customerRepositoryPort).deleteCustomer(baseCustomer);
	}

	@Test
	void deleteCustomer_whenNotFound_thenThrowException() {
		when(customerRepositoryPort.findCustomerById(1L)).thenReturn(Optional.empty());
		assertThrows(CustomerNotFoundException.class, () -> customerService.deleteCustomer(1L));
	}

	// ---------- CREATE ADDRESS CUSTOMER ----------
	@Test
	void createAddressCustomer_whenCustomerFound_thenAddAddress() {
		when(customerRepositoryPort.findCustomerById(1L)).thenReturn(Optional.of(baseCustomer));
		when(customerRepositoryPort.createAddressCustomer(any())).thenReturn(baseCustomer);

		Customer result = customerService.createAddressCustomer(1L, address);
		assertEquals(baseCustomer, result);
		verify(customerRepositoryPort).createAddressCustomer(baseCustomer);
	}

	@Test
	void createAddressCustomer_whenCustomerNotFound_thenThrowException() {
		when(customerRepositoryPort.findCustomerById(99L)).thenReturn(Optional.empty());
		assertThrows(CustomerNotFoundException.class, () -> customerService.createAddressCustomer(99L, address));
	}

	// ---------- UPDATE DEFAULT ADDRESS ----------
	@Test
	void updateDefaultAddress_whenCustomerNotFound_thenThrowException() {
		when(customerRepositoryPort.findCustomerById(1L)).thenReturn(Optional.empty());
		assertThrows(CustomerNotFoundException.class, () -> customerService.updateDefaultAddress(1L, 100L));
	}

	@Test
	void updateDefaultAddress_whenAddressNotFound_thenThrowException() {
		when(customerRepositoryPort.findCustomerById(1L)).thenReturn(Optional.of(baseCustomer));
		when(addressRepositoryPort.findAddressById(100L)).thenReturn(Optional.empty());
		assertThrows(AddressNotFoundException.class, () -> customerService.updateDefaultAddress(1L, 100L));
	}

	@Test
	void updateDefaultAddress_whenAddressListNull_thenThrowException() {
		baseCustomer.setAddresses(null);
		when(customerRepositoryPort.findCustomerById(1L)).thenReturn(Optional.of(baseCustomer));
		when(addressRepositoryPort.findAddressById(100L)).thenReturn(Optional.of(address));

		assertThrows(AddressNotFoundException.class, () -> customerService.updateDefaultAddress(1L, 100L));
	}

	@Test
	void updateDefaultAddress_whenAddressListEmpty_thenThrowException() {
		baseCustomer.setAddresses(new ArrayList<>());
		when(customerRepositoryPort.findCustomerById(1L)).thenReturn(Optional.of(baseCustomer));
		when(addressRepositoryPort.findAddressById(100L)).thenReturn(Optional.of(address));

		assertThrows(AddressNotFoundException.class, () -> customerService.updateDefaultAddress(1L, 100L));
	}

	@Test
	void updateDefaultAddress_whenAddressNotContained_thenThrowException() {
		baseCustomer.setAddresses(List.of(new Address())); // distinta instancia
		when(customerRepositoryPort.findCustomerById(1L)).thenReturn(Optional.of(baseCustomer));
		when(addressRepositoryPort.findAddressById(100L)).thenReturn(Optional.of(address));

		assertThrows(AddressNotFoundException.class, () -> customerService.updateDefaultAddress(1L, 100L));
	}

	@Test
	void updateDefaultAddress_whenAddressInList_thenSetAsDefault() {
		baseCustomer.setAddresses(new ArrayList<>(List.of(address)));
		when(customerRepositoryPort.findCustomerById(1L)).thenReturn(Optional.of(baseCustomer));
		when(addressRepositoryPort.findAddressById(100L)).thenReturn(Optional.of(address));
		when(customerRepositoryPort.updateDefaultAddress(any())).thenReturn(baseCustomer);

		Customer result = customerService.updateDefaultAddress(1L, 100L);
		assertTrue(result.getAddresses().get(0).isDefault());
		verify(customerRepositoryPort).updateDefaultAddress(baseCustomer);
	}
}
