package io.github.abdoheddaya.inventoryservice.repository;

import io.github.abdoheddaya.inventoryservice.entities.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, String> {}
