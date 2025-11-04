package com.example.productAPI.infrastructure.adapter.in.rest.mapper;

import com.example.productAPI.domain.model.Customer;
import com.example.productAPI.infrastructure.adapter.in.rest.dto.customer.CustomerCreatedDto;
import com.example.productAPI.infrastructure.adapter.in.rest.dto.customer.CustomerResponseDto;
import com.example.productAPI.infrastructure.adapter.in.rest.dto.customer.CustomerUpdatedDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring", uses = AddressDtoMapper.class)
public interface CustomerDtoMapper {
	Customer mapToCustomer(CustomerCreatedDto customerCreatedDto);
	Customer mapToCustomer(CustomerUpdatedDto customerUpdatedDto);
	@Mapping(source = "addresses", target = "addressResponseDtoList")
	CustomerResponseDto mapToCustomerResponseDto(Customer customer);
	List<CustomerResponseDto> mapToCustomerResponseDtoList(List<Customer> customerList);
}
