package com.order_service.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.order_service.model.Order;
//import org.springframework.data.mongodb.repository.MongoRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {
 
	Optional<Order> findFirstByProductIdAndStatus(String productId, String status);
}
