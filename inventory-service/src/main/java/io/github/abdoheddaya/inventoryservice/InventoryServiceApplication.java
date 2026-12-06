package io.github.abdoheddaya.inventoryservice;

import io.github.abdoheddaya.inventoryservice.entities.Product;
import io.github.abdoheddaya.inventoryservice.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.UUID;

@SpringBootApplication
public class InventoryServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(InventoryServiceApplication.class, args);
	}

	@Bean
	CommandLineRunner commandLineRunner(ProductRepository repo) {
		return args -> {
			repo.save(Product.builder().id(UUID.randomUUID().toString()).name("Computer").price(1200).quantity(10).build());
			repo.save(Product.builder().id(UUID.randomUUID().toString()).name("Printer").price(400).quantity(34).build());
			repo.save(Product.builder().id(UUID.randomUUID().toString()).name("Smartphone").price(1100).quantity(5).build());
		};
	}
}
