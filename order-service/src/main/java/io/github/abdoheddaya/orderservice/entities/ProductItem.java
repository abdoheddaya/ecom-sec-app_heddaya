package io.github.abdoheddaya.orderservice.entities;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.github.abdoheddaya.orderservice.model.Product;
import jakarta.persistence.*;
import lombok.*;

@Entity
@NoArgsConstructor
@AllArgsConstructor @Builder @Getter @Setter @ToString
public class ProductItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String productId;
    private double price;
    private int quantity;
    @ManyToOne
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)  // évite la boucle infinie JSON
    private Order order;
    @Transient
    private Product product;   // rempli via Feign
}
