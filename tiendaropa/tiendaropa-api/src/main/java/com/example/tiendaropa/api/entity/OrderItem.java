package com.example.tiendaropa.api.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Entity
@Table(name = "order_items")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderItem {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotNull(message = "Order ID is required")
    @Column(nullable = false)
    private Long orderId;
    
    @NotNull(message = "Product ID is required")
    @Column(nullable = false)
    private Long productId;
    
    @NotBlank(message = "Product name is required")
    @Column(nullable = false)
    private String productName;
    
    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    @Column(nullable = false)
    private Integer quantity;
    
    @NotNull(message = "Price at purchase is required")
    @Min(value = 0, message = "Price must be positive")
    @Column(nullable = false)
    private Double priceAtPurchase;
}
