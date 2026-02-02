package com.example.tiendaropa.api.controller;

import com.example.tiendaropa.api.entity.OrderItem;
import com.example.tiendaropa.api.service.OrderItemService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/order-items")
@RequiredArgsConstructor
@Tag(name = "Order Items", description = "Order item management APIs")
@CrossOrigin(origins = "*")
public class OrderItemController {
    
    private final OrderItemService orderItemService;
    
    @GetMapping
    @Operation(summary = "Get all order items")
    public ResponseEntity<List<OrderItem>> getAllOrderItems() {
        return ResponseEntity.ok(orderItemService.getAllOrderItems());
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get order item by ID")
    public ResponseEntity<OrderItem> getOrderItemById(@PathVariable Long id) {
        return orderItemService.getOrderItemById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/order/{orderId}")
    @Operation(summary = "Get order items by order ID")
    public ResponseEntity<List<OrderItem>> getOrderItemsByOrderId(@PathVariable Long orderId) {
        return ResponseEntity.ok(orderItemService.getOrderItemsByOrderId(orderId));
    }
    
    @PostMapping
    @Operation(summary = "Create new order item")
    public ResponseEntity<OrderItem> createOrderItem(@RequestBody @Valid OrderItem orderItem) {
        OrderItem createdItem = orderItemService.createOrderItem(orderItem);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdItem);
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "Update order item")
    public ResponseEntity<OrderItem> updateOrderItem(@PathVariable Long id, @RequestBody @Valid OrderItem orderItem) {
        try {
            OrderItem updatedItem = orderItemService.updateOrderItem(id, orderItem);
            return ResponseEntity.ok(updatedItem);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete order item")
    public ResponseEntity<Void> deleteOrderItem(@PathVariable Long id) {
        orderItemService.deleteOrderItem(id);
        return ResponseEntity.noContent().build();
    }
}
