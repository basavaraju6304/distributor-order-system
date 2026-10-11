package com.abc.order_management.repository;

import com.abc.order_management.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findAllByOrderByCreatedAtDesc();

    List<Order> findByDistributorIdOrderByCreatedAtDesc(Long distributorId);

    Optional<Order> findByIdAndDistributorId(Long id, Long distributorId);
}