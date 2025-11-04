package com.example.productAPI.infrastructure.adapter.in.rest.mapper;

import com.example.productAPI.domain.model.Address;
import com.example.productAPI.infrastructure.adapter.in.rest.dto.address.AddressCreatedDto;
import com.example.productAPI.infrastructure.adapter.in.rest.dto.address.AddressResponseDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AddressDtoMapper {
	@Mapping(source = "default", target = "default")
	Address mapToAddress(AddressCreatedDto addressCreatedDto);
	@Mapping(target = "line", expression = "java(address.getLine1() + ' ' + address.getLine2())")
	@Mapping(source = "customer.id", target = "customerId")
	AddressResponseDto mapToAddressResponseDto(Address address);
	List<AddressResponseDto> mapToResponseDtoList(List<Address> addressList);
}
