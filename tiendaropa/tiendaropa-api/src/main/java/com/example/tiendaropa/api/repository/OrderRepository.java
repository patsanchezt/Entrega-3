package com.example.tiendaropa.api.repository;

import com.example.tiendaropa.api.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    
    List<Order> findByUserRutOrderByCreatedAtDesc(String userRut);
}
