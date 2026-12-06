package io.github.abdoheddaya.orderservice.web;

import io.github.abdoheddaya.orderservice.entities.Order;
import io.github.abdoheddaya.orderservice.repositories.OrderRepository;
import io.github.abdoheddaya.orderservice.restClients.InventoryRestClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class OrderRestController {
    private final OrderRepository orderRepository;
    private final InventoryRestClient inventoryRestClient;

    public OrderRestController(OrderRepository o, InventoryRestClient i) {
        this.orderRepository = o;
        this.inventoryRestClient = i;
    }

    @GetMapping("/orders")
    public List<Order> findAllOrders() {
        List<Order> orders = orderRepository.findAll();
        orders.forEach(o -> o.getProductItems().forEach(pi ->
                pi.setProduct(inventoryRestClient.findProductById(pi.getProductId()))));
        return orders;
    }

    @GetMapping("/orders/{id}")
    public Order findOrderById(@PathVariable String id) {
        Order order = orderRepository.findById(id).get();
        order.getProductItems().forEach(pi ->
                pi.setProduct(inventoryRestClient.findProductById(pi.getProductId())));
        return order;
    }
}