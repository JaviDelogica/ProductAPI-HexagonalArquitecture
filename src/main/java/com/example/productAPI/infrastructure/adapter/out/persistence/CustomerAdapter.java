package com.example.productAPI.infrastructure.adapter.out.persistence;

import com.example.productAPI.application.port.repository.CustomerRepositoryPort;
import com.example.productAPI.domain.model.Customer;
import com.example.productAPI.infrastructure.adapter.out.entity.CustomerEntity;
import com.example.productAPI.infrastructure.adapter.out.mapper.CustomerEntityMapper;
import com.example.productAPI.infrastructure.repository.jpa.CustomerJpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class CustomerAdapter implements CustomerRepositoryPort {

	private final CustomerJpaRepository customerJpaRepository;
	private final CustomerEntityMapper customerEntityMapper;

	public CustomerAdapter(CustomerJpaRepository customerJpaRepository, CustomerEntityMapper customerEntityMapper) {
		this.customerJpaRepository = customerJpaRepository;
		this.customerEntityMapper = customerEntityMapper;
	}

	@Override
	public Customer createCustomer(Customer customer) {
		CustomerEntity customerEntity = customerEntityMapper.mapToCustomerEntity(customer);
		return customerEntityMapper.mapToCustomer(customerJpaRepository.save(customerEntity));
	}

	@Override
	public Page<Customer> findAll(Pageable pageable) {
		Page<CustomerEntity> entityPage = customerJpaRepository.findAll(pageable);
		return entityPage.map(customerEntityMapper::mapToCustomer);
	}

	@Override
	public Page<Customer> findByEmailContainingIgnoreCase(String email, Pageable pageable) {
		Page<CustomerEntity> entityPage = customerJpaRepository.findByEmailContainingIgnoreCase(email, pageable);
		return entityPage.map(customerEntityMapper::mapToCustomer);
	}

	@Override
	public Optional<Customer> findCustomerById(Long id) {
		Optional<CustomerEntity> customerEntityOpt = customerJpaRepository.findById(id);
		return customerEntityOpt.map(customerEntityMapper::mapToCustomer);
	}

	@Override
	public Optional<Customer> findCustomerByEmail(String email) {
		Optional<CustomerEntity> customerEntityOpt = customerJpaRepository.findByEmail(email);
		return customerEntityOpt.map(customerEntityMapper::mapToCustomer);
	}

	@Override
	public Customer updateCustomer(Customer customer) {
		CustomerEntity customerEntity = customerEntityMapper.mapToCustomerEntity(customer);
		return customerEntityMapper.mapToCustomer(customerJpaRepository.save(customerEntity));
	}

	@Override
	public void deleteCustomer(Customer customer) {
		CustomerEntity customerEntity = customerEntityMapper.mapToCustomerEntity(customer);
		customerJpaRepository.delete(customerEntity);
	}

	@Override
	public Customer createAddressCustomer(Customer customer) {
		CustomerEntity customerEntity = customerEntityMapper.mapToCustomerEntity(customer);
		return customerEntityMapper.mapToCustomer(customerJpaRepository.save(customerEntity));
	}

	@Override
	public Customer updateDefaultAddress(Customer customer) {
		CustomerEntity customerEntity = customerEntityMapper.mapToCustomerEntity(customer);
		return customerEntityMapper.mapToCustomer(customerJpaRepository.save(customerEntity));
	}

}
