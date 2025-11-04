package com.example.productAPI.application.port.usecase;

import com.example.productAPI.domain.model.Address;
import com.example.productAPI.domain.model.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CustomerUsecase {
	Page<Customer> findAllCustomers(String email, Pageable pageable);
	Customer findCustomerById(Long id);
	Customer createCustomer(Customer customer);
	Customer updateCustomer(Long id, Customer customer);
	void deleteCustomer(Long id);
	Customer createAddressCustomer(Long customerId, Address address);
	Customer updateDefaultAddress(Long customerId, Long addressId);
}
