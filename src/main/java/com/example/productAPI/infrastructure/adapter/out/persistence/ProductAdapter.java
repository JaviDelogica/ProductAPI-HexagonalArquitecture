package com.example.productAPI.infrastructure.adapter.out.persistence;

import com.example.productAPI.application.port.repository.ProductRepositoryPort;
import com.example.productAPI.domain.model.Product;
import com.example.productAPI.infrastructure.adapter.out.entity.ProductEntity;
import com.example.productAPI.infrastructure.adapter.out.mapper.ProductEntityMapper;
import com.example.productAPI.infrastructure.repository.jpa.ProductJpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class ProductAdapter implements ProductRepositoryPort {

	private final ProductJpaRepository productJpaRepository;
	private final ProductEntityMapper productEntityMapper;

	public ProductAdapter(ProductJpaRepository productJpaRepository, ProductEntityMapper productEntityMapper) {
		this.productJpaRepository = productJpaRepository;
		this.productEntityMapper = productEntityMapper;
	}

	@Override
	public Product createProduct(Product product) {
		ProductEntity productEntity = productEntityMapper.mapToProductEntity(product);
		return (productEntityMapper.mapToProduct(productJpaRepository.save(productEntity)));
	}

	@Override
	public Page<Product> findAll(Pageable pageable) {
		Page<ProductEntity> productEntityList = productJpaRepository.findAll(pageable);
		return productEntityList.map(productEntityMapper::mapToProduct);
	}

	@Override
	public Page<Product> findByFilters(String name, Boolean active, Pageable pageable) {
		Page<ProductEntity> entityPage = productJpaRepository.findByFilters(name, active, pageable);
		return entityPage.map(productEntityMapper::mapToProduct);
	}

	@Override
	public Optional<Product> findProductById(Long id) {
		Optional<ProductEntity> productEntityOpt = productJpaRepository.findById(id);
		return productEntityOpt.map(productEntityMapper::mapToProduct);
	}

	@Override
	public Optional<Product> findProductBySku(String sku) {
		Optional<ProductEntity> productEntityOpt = productJpaRepository.findBySku(sku);
		return productEntityOpt.map(productEntityMapper::mapToProduct);
	}

	@Override
	public Product updateProduct(Product product) {
		ProductEntity productEntity = productEntityMapper.mapToProductEntity(product);
		return productEntityMapper.mapToProduct(productJpaRepository.save(productEntity));
	}

	@Override
	public void deleteProduct(Product product) {
		productJpaRepository.delete(productEntityMapper.mapToProductEntity(product));
	}
}
