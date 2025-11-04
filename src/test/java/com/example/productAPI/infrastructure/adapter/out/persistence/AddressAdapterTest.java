package com.example.productAPI.infrastructure.adapter.out.persistence;

import com.example.productAPI.domain.model.Address;
import com.example.productAPI.infrastructure.adapter.out.entity.AddressEntity;
import com.example.productAPI.infrastructure.adapter.out.mapper.AddressEntityMapper;
import com.example.productAPI.infrastructure.repository.jpa.AddressJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AddressAdapterTest {

	@Mock
	private AddressJpaRepository addressJpaRepository;

	@Mock
	private AddressEntityMapper addressEntityMapper;

	@InjectMocks
	private AddressAdapter addressAdapter;

	private AddressEntity entity;
	private Address domain;

	@BeforeEach
	void setup() {
		entity = new AddressEntity();
		entity.setId(1L);
		entity.setLine1("Main St");

		domain = new Address();
		domain.setId(1L);
		domain.setLine1("Main St");
	}

	@Test
	void findAddressById_whenFound_shouldReturnMappedAddress() {
		when(addressJpaRepository.findById(1L)).thenReturn(Optional.of(entity));
		when(addressEntityMapper.mapToAddress(entity)).thenReturn(domain);

		Optional<Address> result = addressAdapter.findAddressById(1L);

		assertTrue(result.isPresent());
		assertEquals(domain, result.get());
		verify(addressJpaRepository).findById(1L);
		verify(addressEntityMapper).mapToAddress(entity);
	}

	@Test
	void findAddressById_whenNotFound_shouldReturnEmptyOptional() {
		when(addressJpaRepository.findById(99L)).thenReturn(Optional.empty());

		Optional<Address> result = addressAdapter.findAddressById(99L);

		assertTrue(result.isEmpty());
		verify(addressJpaRepository).findById(99L);
		verify(addressEntityMapper, never()).mapToAddress(any());
	}
}
