package com.example.productAPI.infrastructure.adapter.out.mapper;

import com.example.productAPI.domain.model.Customer;
import com.example.productAPI.infrastructure.adapter.out.entity.CustomerEntity;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring", uses = AddressEntityMapper.class)
public interface CustomerEntityMapper {

	@Mapping(source = "addressEntities", target = "addresses")
	Customer mapToCustomer(CustomerEntity customerEntity);

	@Mapping(source = "addresses", target = "addressEntities")
	CustomerEntity mapToCustomerEntity(Customer customer);

	List<Customer> mapToCustomerList(List<CustomerEntity> customerEntityList);

	@AfterMapping
	default void linkAddresses(@MappingTarget CustomerEntity customerEntity) {
		if (customerEntity.getAddressEntities() != null) {
			customerEntity.getAddressEntities()
					.forEach(address -> address.setCustomerEntity(customerEntity));
		}
	}
}
