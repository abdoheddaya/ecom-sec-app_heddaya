package io.github.abdoheddaya.orderservice.repositories;

import io.github.abdoheddaya.orderservice.entities.ProductItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductItemRepository extends JpaRepository<ProductItem, Long> {}
