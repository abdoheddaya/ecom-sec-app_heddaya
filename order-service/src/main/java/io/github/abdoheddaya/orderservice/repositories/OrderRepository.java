package io.github.abdoheddaya.orderservice.repositories;

import io.github.abdoheddaya.orderservice.entities.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, String> {}
