package com.example.tiendaropa.api.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Order {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "User RUT is required")
    @Column(nullable = false)
    private String userRut;
    
    @NotNull(message = "Total amount is required")
    @Min(value = 0, message = "Total amount must be positive")
    @Column(nullable = false)
    private Double totalAmount;
    
    @NotBlank(message = "Status is required")
    @Column(nullable = false)
    private String status;
    
    @Column(nullable = false)
    private Long createdAt;
    
    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = System.currentTimeMillis();
        }
    }
}
