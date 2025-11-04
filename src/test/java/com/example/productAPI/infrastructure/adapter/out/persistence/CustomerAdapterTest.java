package com.example.productAPI.infrastructure.adapter.out.persistence;

import com.example.productAPI.domain.model.Customer;
import com.example.productAPI.infrastructure.adapter.out.entity.CustomerEntity;
import com.example.productAPI.infrastructure.adapter.out.mapper.CustomerEntityMapper;
import com.example.productAPI.infrastructure.repository.jpa.CustomerJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerAdapterTest {

	@Mock
	private CustomerJpaRepository customerJpaRepository;

	@Mock
	private CustomerEntityMapper customerEntityMapper;

	@InjectMocks
	private CustomerAdapter customerAdapter;

	private Customer customer;
	private CustomerEntity entity;

	@BeforeEach
	void setup() {
		customer = new Customer();
		customer.setId(1L);
		customer.setEmail("test@example.com");

		entity = new CustomerEntity();
		entity.setId(1L);
		entity.setEmail("test@example.com");
	}

	@Test
	void createCustomer_shouldSaveAndReturnMappedCustomer() {
		when(customerEntityMapper.mapToCustomerEntity(customer)).thenReturn(entity);
		when(customerJpaRepository.save(entity)).thenReturn(entity);
		when(customerEntityMapper.mapToCustomer(entity)).thenReturn(customer);

		Customer result = customerAdapter.createCustomer(customer);

		assertEquals(customer, result);
		verify(customerJpaRepository).save(entity);
	}

	@Test
	void findAll_shouldReturnPagedCustomers() {
		Page<CustomerEntity> page = new PageImpl<>(List.of(entity));
		when(customerJpaRepository.findAll(any(Pageable.class))).thenReturn(page);
		when(customerEntityMapper.mapToCustomer(entity)).thenReturn(customer);

		Page<Customer> result = customerAdapter.findAll(PageRequest.of(0, 10));

		assertEquals(1, result.getTotalElements());
		verify(customerJpaRepository).findAll(any(Pageable.class));
	}

	@Test
	void findByEmailContainingIgnoreCase_shouldReturnPagedResult() {
		Page<CustomerEntity> page = new PageImpl<>(List.of(entity));
		when(customerJpaRepository.findByEmailContainingIgnoreCase(eq("test"), any())).thenReturn(page);
		when(customerEntityMapper.mapToCustomer(entity)).thenReturn(customer);

		Page<Customer> result = customerAdapter.findByEmailContainingIgnoreCase("test", PageRequest.of(0, 5));
		assertEquals(1, result.getTotalElements());
	}

	@Test
	void findCustomerById_shouldReturnMappedCustomer() {
		when(customerJpaRepository.findById(1L)).thenReturn(Optional.of(entity));
		when(customerEntityMapper.mapToCustomer(entity)).thenReturn(customer);

		Optional<Customer> result = customerAdapter.findCustomerById(1L);

		assertTrue(result.isPresent());
		assertEquals(customer, result.get());
	}

	@Test
	void findCustomerById_whenEmpty_shouldReturnEmpty() {
		when(customerJpaRepository.findById(1L)).thenReturn(Optional.empty());
		Optional<Customer> result = customerAdapter.findCustomerById(1L);
		assertTrue(result.isEmpty());
	}

	@Test
	void findCustomerByEmail_shouldReturnCustomer() {
		when(customerJpaRepository.findByEmail("test@example.com")).thenReturn(Optional.of(entity));
		when(customerEntityMapper.mapToCustomer(entity)).thenReturn(customer);

		Optional<Customer> result = customerAdapter.findCustomerByEmail("test@example.com");

		assertTrue(result.isPresent());
		assertEquals(customer, result.get());
	}

	@Test
	void updateCustomer_shouldSaveAndReturnCustomer() {
		when(customerEntityMapper.mapToCustomerEntity(customer)).thenReturn(entity);
		when(customerJpaRepository.save(entity)).thenReturn(entity);
		when(customerEntityMapper.mapToCustomer(entity)).thenReturn(customer);

		Customer result = customerAdapter.updateCustomer(customer);

		assertEquals(customer, result);
	}

	@Test
	void deleteCustomer_shouldCallRepositoryDelete() {
		when(customerEntityMapper.mapToCustomerEntity(customer)).thenReturn(entity);
		customerAdapter.deleteCustomer(customer);
		verify(customerJpaRepository).delete(entity);
	}

	@Test
	void createAddressCustomer_shouldSaveAndReturnCustomer() {
		when(customerEntityMapper.mapToCustomerEntity(customer)).thenReturn(entity);
		when(customerJpaRepository.save(entity)).thenReturn(entity);
		when(customerEntityMapper.mapToCustomer(entity)).thenReturn(customer);

		Customer result = customerAdapter.createAddressCustomer(customer);

		assertEquals(customer, result);
	}

	@Test
	void updateDefaultAddress_shouldSaveAndReturnCustomer() {
		when(customerEntityMapper.mapToCustomerEntity(customer)).thenReturn(entity);
		when(customerJpaRepository.save(entity)).thenReturn(entity);
		when(customerEntityMapper.mapToCustomer(entity)).thenReturn(customer);

		Customer result = customerAdapter.updateDefaultAddress(customer);

		assertEquals(customer, result);
	}
}
