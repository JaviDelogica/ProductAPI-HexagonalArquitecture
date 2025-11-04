package com.example.productAPI.infrastructure.repository.jpa;

import com.example.productAPI.infrastructure.adapter.out.entity.CustomerEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CustomerJpaRepository extends JpaRepository<CustomerEntity, Long> {
	@EntityGraph(attributePaths = "addressEntities")
	Page<CustomerEntity> findAll(Pageable pageable);
	Page<CustomerEntity> findByEmailContainingIgnoreCase(String email, Pageable pageable);
	Optional<CustomerEntity> findByEmail(String email);
}
