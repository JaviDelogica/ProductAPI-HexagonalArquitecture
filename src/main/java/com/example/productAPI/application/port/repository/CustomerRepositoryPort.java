package com.example.productAPI.application.port.repository;

import com.example.productAPI.domain.model.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface CustomerRepositoryPort {
	Page<Customer> findAll(Pageable pageable);
	Page<Customer> findByEmailContainingIgnoreCase(String email, Pageable pageable);
	Optional<Customer> findCustomerById(Long id);
	Optional<Customer> findCustomerByEmail(String email);
	Customer createCustomer(Customer customer);
	Customer updateCustomer(Customer customer);
	void deleteCustomer(Customer customer);
	Customer createAddressCustomer(Customer customer);
	Customer updateDefaultAddress(Customer customer);
}
