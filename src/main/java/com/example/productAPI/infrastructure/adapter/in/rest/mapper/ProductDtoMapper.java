package com.example.productAPI.infrastructure.adapter.in.rest.mapper;

import com.example.productAPI.domain.model.Product;
import com.example.productAPI.infrastructure.adapter.in.rest.dto.product.ProductCreatedDto;
import com.example.productAPI.infrastructure.adapter.in.rest.dto.product.ProductResponseDto;
import com.example.productAPI.infrastructure.adapter.in.rest.dto.product.ProductUpdatedDto;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ProductDtoMapper {
	Product mapToProduct(ProductCreatedDto productCreatedDto);
	Product mapToProduct(ProductUpdatedDto productUpdatedDto);
	ProductResponseDto mapToProductResponseDto(Product product);
	List<ProductResponseDto> mapToProductResponseDtoList(List<Product> productList);
}
