package com.example.productAPI.infrastructure.repository.jpa;

import com.example.productAPI.domain.model.OrderStatus;
import com.example.productAPI.infrastructure.adapter.out.entity.OrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface OrderJpaRepository extends JpaRepository<OrderEntity, Long> {
	@Query("""
    SELECT o FROM OrderEntity o
    WHERE (:customerId IS NULL OR o.customerEntity.id = :customerId)
      AND (:fromDate IS NULL OR o.orderDate >= :fromDate)
      AND (:toDate IS NULL OR o.orderDate <= :toDate)
      AND (:status IS NULL OR o.status = :status)
""")
	List<OrderEntity> findOrdersByFilters(
			@Param("customerId") Long customerId,
			@Param("fromDate") LocalDateTime fromDate,
			@Param("toDate") LocalDateTime toDate,
			@Param("status") OrderStatus status
	);
}
