package com.example.productAPI.application.service;

import com.example.productAPI.application.port.repository.AddressRepositoryPort;
import com.example.productAPI.application.port.repository.CustomerRepositoryPort;
import com.example.productAPI.application.port.usecase.CustomerUsecase;
import com.example.productAPI.domain.exception.AddressNotFoundException;
import com.example.productAPI.domain.exception.CustomerExistException;
import com.example.productAPI.domain.exception.CustomerNotFoundException;
import com.example.productAPI.domain.model.Address;
import com.example.productAPI.domain.model.Customer;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Map;

@Slf4j
@Service
public class CustomerService implements CustomerUsecase {

	private final CustomerRepositoryPort customerRepositoryPort;
	private final AddressRepositoryPort addressRepositoryPort;

	public CustomerService(CustomerRepositoryPort customerRepositoryPort, AddressRepositoryPort addressRepositoryPort) {
		this.customerRepositoryPort = customerRepositoryPort;
		this.addressRepositoryPort = addressRepositoryPort;
	}

	@Transactional
	@Override
	public Customer createCustomer(Customer customer) {
		log.debug("Creating customer: {}", customer);
		if (customerRepositoryPort.findCustomerByEmail(customer.getEmail()).isPresent()) {
			log.error("Customer with email {} already exists", customer.getEmail());
			throw new CustomerExistException(
					"api/customers",
					"The customer with EMAIL: " + customer.getEmail() + " already exist",
					Map.of("field", "Customer " + customer.getEmail(), "message", "A new customer must to have a new EMAIL")
			);
		}
		log.info("Customer with email {} does not exist. Proceeding to create.", customer.getEmail());
		return customerRepositoryPort.createCustomer(customer);
	}

	@Override
	public Page<Customer> findAllCustomers(String email, Pageable pageable) {
		log.debug("Finding customers with email containing: {}", email);
		if (email == null || email.isEmpty()) {
			log.info("No email filter provided. Retrieving all customers.");
			return customerRepositoryPort.findAll(pageable);
		}
		log.info("Email filter provided: {}. Retrieving matching customers.", email);
		return customerRepositoryPort.findByEmailContainingIgnoreCase(email, pageable);
	}

	@Override
	public Customer findCustomerById(Long id) {
		log.info("Finding customer by ID: {}", id);
		return customerRepositoryPort.findCustomerById(id)
				.orElseThrow(() -> new CustomerNotFoundException(
						"/api/customers/" + id,
						"The customer ["+id+"] not found ",
						Map.of("field", "ID: " + id, "message", "Must to be registered")
				));
	}

	@Transactional
	@Override
	public Customer updateCustomer(Long id, Customer customer) {
		log.debug("Updating customer with ID: {}", id);
		Customer updated = customerRepositoryPort.findCustomerById(id)
				.orElseThrow(() -> new CustomerNotFoundException(
						"/api/customers/" + id,
						"The customer ["+id+"] not found ",
						Map.of("field", "ID: " + id, "message", "Must to be registered")
				));
		if (customer.getFullName() != null) updated.setFullName(customer.getFullName());
		if (customer.getEmail() != null) updated.setEmail(customer.getEmail());
		if (customer.getPhone() != null) updated.setPhone(customer.getPhone());
		if (customer.getAddresses() != null) updated.setAddresses(customer.getAddresses());
		log.info("Customer with ID: {} updated successfully", id);
		return customerRepositoryPort.updateCustomer(updated);
	}

	@Transactional
	@Override
	public void deleteCustomer(Long id) {
		log.warn("Deleting customer with ID: {}", id);
		Customer customer = customerRepositoryPort.findCustomerById(id)
						.orElseThrow(() -> new CustomerNotFoundException(
								"/api/customers/" + id,
								"The customer ["+id+"] not found ",
								Map.of("field", "ID: " + id, "message", "Must to be registered")
						));
		log.info("Deleting customer with ID: {}", id);
		customerRepositoryPort.deleteCustomer(customer);
	}

	@Transactional
	@Override
	public Customer createAddressCustomer(Long customerId, Address address) {
		log.debug("Creating address for customer ID: {}", customerId);
		Customer customer = customerRepositoryPort.findCustomerById(customerId)
				.orElseThrow(() -> new CustomerNotFoundException(
						"/api/customers/" + customerId + "/addresses",
						"The customer ["+customerId+"] not found",
						Map.of("field", "ID: " + customerId,
								"message", "The customer must to be registered to add a new address")
				));
		customer.addAddress(address);
		log.info("Address added to customer ID: {}", customerId);
		return customerRepositoryPort.createAddressCustomer(customer);
	}

	@Transactional
	@Override
	public Customer updateDefaultAddress(Long customerId, Long addressId) {
		log.debug("Updating default address for customer ID: {} to address ID: {}", customerId, addressId);
		Customer customer = customerRepositoryPort.findCustomerById(customerId)
				.orElseThrow(() -> new CustomerNotFoundException(
						"/api/customers/"+customerId+"/addresses/"+addressId+"/default",
						"The customer ["+customerId+"] not found",
						Map.of("field", "ID: " + customerId,
								"message", "The customer must to be registered")
				));
		Address address = addressRepositoryPort.findAddressById(addressId)
				.orElseThrow(() -> new AddressNotFoundException(
						"/api/customers/"+customerId+"/addresses/"+addressId+"/default",
						"The address ["+addressId+"] not found",
						Map.of("field", "ID: " + addressId,
								"message", "The address must to be registered")
				));
		if (customer.getAddresses() == null
			|| customer.getAddresses().isEmpty()
			|| !customer.getAddresses().contains(address)) {
			log.error("Address ID: {} not found in customer ID: {} addresses list", addressId, customerId);
				throw new AddressNotFoundException(
						"/api/customers/"+customerId+"/addresses/"+addressId+"/default",
						"The address ["+addressId+"] not found in the Customer's addresses list",
						Map.of("field", "ID: " + addressId,
								"message", "The customer must to have registered the address")
				);
		}
		for (Address a : customer.getAddresses()) {
			a.setDefault(a.getId().equals(addressId));
		}
		log.info("Default address for customer ID: {} updating to address ID: {}", customerId, addressId);
		return customerRepositoryPort.updateDefaultAddress(customer);
	}

}
