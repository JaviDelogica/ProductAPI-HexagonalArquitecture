package com.example.productAPI.infrastructure.repository.jpa;

import com.example.productAPI.infrastructure.adapter.out.entity.ProductEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ProductJpaRepository extends JpaRepository<ProductEntity, Long> {
	Optional<ProductEntity> findBySku(String sku);

	@Query("""
        SELECT p FROM ProductEntity p
        WHERE (:name IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :name, '%')))
          AND (:active IS NULL OR p.active = :active)
    """)
	Page<ProductEntity> findByFilters(
			@Param("name") String name,
			@Param("active") Boolean active,
			Pageable pageable
	);
}
