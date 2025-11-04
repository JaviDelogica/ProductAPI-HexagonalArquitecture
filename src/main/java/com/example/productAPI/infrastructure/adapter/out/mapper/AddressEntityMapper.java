package com.example.productAPI.infrastructure.adapter.out.mapper;

import com.example.productAPI.domain.model.Address;
import com.example.productAPI.infrastructure.adapter.out.entity.AddressEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AddressEntityMapper {

	@Mapping(source = "default", target = "default")
	@Mapping(source = "customerEntity", target = "customer")
	Address mapToAddress(AddressEntity addressEntity);

	@Mapping(source = "default", target = "isDefault")
	@Mapping(source = "customer", target = "customerEntity")
	AddressEntity mapToAddressEntity(Address address);

	List<Address> mapToAddressList(List<AddressEntity> addressEntityList);
}
