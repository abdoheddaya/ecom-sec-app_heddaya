package io.github.abdoheddaya.orderservice;

import io.github.abdoheddaya.orderservice.entities.Order;
import io.github.abdoheddaya.orderservice.entities.OrderState;
import io.github.abdoheddaya.orderservice.entities.ProductItem;
import io.github.abdoheddaya.orderservice.model.Product;
import io.github.abdoheddaya.orderservice.repositories.OrderRepository;
import io.github.abdoheddaya.orderservice.repositories.ProductItemRepository;
import io.github.abdoheddaya.orderservice.restClients.InventoryRestClient;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;

import java.time.LocalDate;
import java.util.List;
import java.util.Random;
import java.util.UUID;

@SpringBootApplication
@EnableFeignClients
public class OrderServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(OrderServiceApplication.class, args);
	}

	@Bean
	CommandLineRunner start(
			OrderRepository orderRepository,
			ProductItemRepository productItemRepository,
			InventoryRestClient inventoryRestClient) {

		return args -> {

			// Avoid generating orders on every restart
			if (orderRepository.count() > 0) return;

			// Fetch products from Inventory-Service
			List<Product> products = inventoryRestClient.getAllProducts();

			Random random = new Random();

			for (int i = 0; i < 4; i++) {

				Order order = orderRepository.save(Order.builder()
						.id(UUID.randomUUID().toString())
						.date(LocalDate.now())
						.state(OrderState.PENDING)
						.build());

				products.forEach(product ->
						productItemRepository.save(ProductItem.builder()
								.productId(product.getId())
								.order(order)
								.quantity(random.nextInt(20) + 1)
								.price(product.getPrice())
								.build()));
			}
		};
	}
}