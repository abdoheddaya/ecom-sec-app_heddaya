package io.github.abdoheddaya.orderservice;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.convention.TestBean;
import org.springframework.beans.factory.annotation.Autowired;
import io.github.abdoheddaya.orderservice.model.Product;
import io.github.abdoheddaya.orderservice.restClients.InventoryRestClient;
import io.github.abdoheddaya.orderservice.repositories.OrderRepository;
import io.github.abdoheddaya.orderservice.repositories.ProductItemRepository;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@SpringBootTest
class OrderServiceApplicationTests {

	@TestBean(methodName = "testInventory")
	InventoryRestClient inventory;

	@Autowired
	OrderRepository orders;

	@Autowired
	ProductItemRepository items;

	@Test
	void seedsOrdersUsingInventoryProducts() {
		assertThat(orders.count()).isEqualTo(4);
		assertThat(items.count()).isEqualTo(4);
	}

	static InventoryRestClient testInventory() {
			InventoryRestClient client = mock(InventoryRestClient.class);
			when(client.getAllProducts()).thenReturn(List.of(
					new Product("demo-product", "Demo", 25.0, 10)));
			return client;
	}
}
