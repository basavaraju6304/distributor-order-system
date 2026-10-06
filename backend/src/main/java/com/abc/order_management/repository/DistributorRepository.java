package com.abc.order_management.repository;

import com.abc.order_management.entity.Distributor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DistributorRepository extends JpaRepository<Distributor, Long> {

    List<Distributor> findByActiveTrue();
    boolean existsByPhone(String phone);
}
