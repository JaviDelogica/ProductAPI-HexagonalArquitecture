package com.example.productAPI.application.port.repository;

import com.example.productAPI.domain.model.Address;

import java.util.Optional;

public interface AddressRepositoryPort {
	Optional<Address> findAddressById(Long addressId);
}
