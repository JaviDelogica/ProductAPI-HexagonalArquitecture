package com.example.productAPI.infrastructure.adapter.out.persistence;

import com.example.productAPI.application.port.repository.AddressRepositoryPort;
import com.example.productAPI.domain.model.Address;
import com.example.productAPI.infrastructure.adapter.out.entity.AddressEntity;
import com.example.productAPI.infrastructure.adapter.out.mapper.AddressEntityMapper;
import com.example.productAPI.infrastructure.repository.jpa.AddressJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class AddressAdapter implements AddressRepositoryPort {

	private final AddressJpaRepository addressJpaRepository;
	private final AddressEntityMapper addressEntityMapper;

	public AddressAdapter(AddressJpaRepository addressJpaRepository, AddressEntityMapper addressEntityMapper) {
		this.addressJpaRepository = addressJpaRepository;
		this.addressEntityMapper = addressEntityMapper;
	}

	@Override
	public Optional<Address> findAddressById(Long addressId) {
		Optional<AddressEntity> addressEntity = addressJpaRepository.findById(addressId);
		return addressEntity.map(addressEntityMapper::mapToAddress);
	}
}
