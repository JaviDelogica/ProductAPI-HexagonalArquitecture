package com.example.productAPI.infrastructure.repository.jpa;

import com.example.productAPI.infrastructure.adapter.out.entity.AddressEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AddressJpaRepository extends JpaRepository<AddressEntity, Long> {
}
