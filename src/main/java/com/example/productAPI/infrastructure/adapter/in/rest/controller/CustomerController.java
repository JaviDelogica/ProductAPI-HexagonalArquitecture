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
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/customers")
public class CustomerController {

	private final CustomerDtoMapper customerDtoMapper;
	private final CustomerUsecase customerUsecase;
	private final AddressDtoMapper addressDtoMapper;

	public CustomerController(CustomerDtoMapper customerDtoMapper, CustomerUsecase customerUsecase, AddressDtoMapper addressDtoMapper) {
		this.customerDtoMapper = customerDtoMapper;
		this.customerUsecase = customerUsecase;
		this.addressDtoMapper = addressDtoMapper;
	}

	@PostMapping
	public ResponseEntity<CustomerResponseDto> createCustomer(@RequestBody CustomerCreatedDto body) {
		log.info("Request POST /api/customers with body: {}", body);
		Customer customer = customerDtoMapper.mapToCustomer(body);
		CustomerResponseDto response = customerDtoMapper.mapToCustomerResponseDto(customerUsecase.createCustomer(customer));
		log.info("Customer created with ID: {}", response.getId());
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	@GetMapping
	public ResponseEntity<Page<CustomerResponseDto>> findCustomers(
			@RequestParam(required = false) String email,
			Pageable pageable)
	{
		log.debug("Request GET /api/customers with email filter: {} and pageable: {}", email, pageable);
		Page<Customer> customerList = customerUsecase.findAllCustomers(email, pageable);
		Page<CustomerResponseDto> response = customerList.map(customerDtoMapper::mapToCustomerResponseDto);
		log.info("Found {} customers", response.getTotalElements());
		return ResponseEntity.ok(response);
	}

	@GetMapping("/{id}")
	public ResponseEntity<CustomerResponseDto> findCustomerById(@PathVariable Long id) {
		log.debug("Request GET /api/customers/{} ", id);
		Customer customer = customerUsecase.findCustomerById(id);
		CustomerResponseDto response = customerDtoMapper.mapToCustomerResponseDto(customer);
		log.info("Customer found: {}", response);
		return ResponseEntity.ok(response);
	}

	@PutMapping("/{id}")
	public ResponseEntity<CustomerResponseDto> updateCustomer(@PathVariable Long id, @RequestBody CustomerUpdatedDto body) {
		log.debug("Request PUT /api/customers/{} with body: {}", id, body);
		Customer customer = customerUsecase.updateCustomer(id, customerDtoMapper.mapToCustomer(body));
		CustomerResponseDto response = customerDtoMapper.mapToCustomerResponseDto(customer);
		log.info("Customer updated: {}", response);
		return ResponseEntity.ok(response);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteCustomer(@PathVariable Long id) {
		log.debug("Request DELETE /api/customers/{} ", id);
		customerUsecase.deleteCustomer(id);
		log.info("Customer with ID: {} deleted", id);
		return ResponseEntity.noContent().build();
	}

	@PostMapping("/{customerId}/addresses")
	public ResponseEntity<CustomerResponseDto> createAddressToCustomer(@PathVariable Long customerId, @RequestBody AddressCreatedDto body) {
		log.debug("Request POST /api/customers/{}/addresses with body: {}", customerId, body);
		Address address = addressDtoMapper.mapToAddress(body);
		Customer customer = customerUsecase.createAddressCustomer(customerId, address);
		CustomerResponseDto response = customerDtoMapper.mapToCustomerResponseDto(customer);
		log.info("Address created for customer ID: {}", customerId);
		return ResponseEntity.ok(response);
	}

	@PutMapping("/{customerId}/addresses/{addressId}/default")
	public ResponseEntity<CustomerResponseDto> updateDefaultAddress(@PathVariable Long customerId, @PathVariable Long addressId) {
		log.debug("Request PUT /api/customers/{}/addresses/{}/default", customerId, addressId);
		Customer customer = customerUsecase.updateDefaultAddress(customerId, addressId);
		CustomerResponseDto response = customerDtoMapper.mapToCustomerResponseDto(customer);
		log.info("Default address updated for customer ID: {}", customerId);
		return ResponseEntity.ok(response);
	}

}
