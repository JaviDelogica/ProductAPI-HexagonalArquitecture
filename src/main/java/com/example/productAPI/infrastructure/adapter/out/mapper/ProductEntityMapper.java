package com.example.productAPI.infrastructure.adapter.out.mapper;

import com.example.productAPI.domain.model.Product;
import com.example.productAPI.infrastructure.adapter.out.entity.ProductEntity;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ProductEntityMapper {

	Product mapToProduct(ProductEntity productEntity);

	ProductEntity mapToProductEntity(Product product);

	List<Product> mapToProductList(List<ProductEntity> productEntityList);
}
