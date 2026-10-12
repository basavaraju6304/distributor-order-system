package com.abc.order_management.repository;

import com.abc.order_management.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import com.abc.order_management.entity.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findAllByOrderByCreatedAtDesc();

    List<Order> findByDistributorIdOrderByCreatedAtDesc(Long distributorId);

    Optional<Order> findByIdAndDistributorId(Long id, Long distributorId);

    Page<Order> findByStatus(OrderStatus status, Pageable pageable);

    Page<Order> findByDistributorId(Long distributorId, Pageable pageable);

    Page<Order> findByDistributorIdAndStatus(Long distributorId, OrderStatus status, Pageable pageable);
}