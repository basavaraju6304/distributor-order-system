package com.abc.order_management.repository;

import com.abc.order_management.entity.Distributor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DistributorRepository extends JpaRepository<Distributor, Long> {

    List<Distributor> findByActiveTrue();

    boolean existsByPhone(String phone);

    Optional<Distributor> findByUserUsername(String username);
}