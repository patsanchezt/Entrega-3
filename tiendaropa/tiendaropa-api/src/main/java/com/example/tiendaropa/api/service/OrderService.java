package com.example.tiendaropa.api.service;

import com.example.tiendaropa.api.dto.CreateOrderRequest;
import com.example.tiendaropa.api.entity.Order;
import com.example.tiendaropa.api.entity.OrderItem;
import com.example.tiendaropa.api.entity.Product;
import com.example.tiendaropa.api.repository.OrderItemRepository;
import com.example.tiendaropa.api.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OrderService {
    
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductService productService;
    
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }
    
    public Optional<Order> getOrderById(Long id) {
        return orderRepository.findById(id);
    }
    
    public List<Order> getOrdersByUserRut(String userRut) {
        return orderRepository.findByUserRutOrderByCreatedAtDesc(userRut);
    }
    
    public List<OrderItem> getOrderItems(Long orderId) {
        return orderItemRepository.findByOrderId(orderId);
    }
    
    @Transactional
    public Order createOrder(CreateOrderRequest request) {
        // Validate stock availability for all items before creating the order
        if (request.getItems() != null) {
            for (CreateOrderRequest.OrderItemDto itemDto : request.getItems()) {
                Product product = productService.getProductById(itemDto.getProductId())
                        .orElseThrow(() -> new RuntimeException("Product not found with id: " + itemDto.getProductId()));
                
                if (product.getStock() < itemDto.getQuantity()) {
                    throw new RuntimeException("Insufficient stock for product: " + product.getName() + 
                            ". Available: " + product.getStock() + ", Requested: " + itemDto.getQuantity());
                }
            }
        }
        
        // Create the order
        Order order = Order.builder()
                .userRut(request.getUserRut())
                .totalAmount(request.getTotalAmount())
                .status(request.getStatus())
                .createdAt(System.currentTimeMillis())
                .build();
        
        Order savedOrder = orderRepository.save(order);
        
        // Create order items and update stock
        if (request.getItems() != null) {
            for (CreateOrderRequest.OrderItemDto itemDto : request.getItems()) {
                // Create order item
                OrderItem orderItem = OrderItem.builder()
                        .orderId(savedOrder.getId())
                        .productId(itemDto.getProductId())
                        .productName(itemDto.getProductName())
                        .quantity(itemDto.getQuantity())
                        .priceAtPurchase(itemDto.getPriceAtPurchase())
                        .build();
                
                orderItemRepository.save(orderItem);
                
                // Update product stock (decrement by quantity purchased)
                Product product = productService.getProductById(itemDto.getProductId())
                        .orElseThrow(() -> new RuntimeException("Product not found with id: " + itemDto.getProductId()));
                
                int newStock = product.getStock() - itemDto.getQuantity();
                productService.updateStock(itemDto.getProductId(), newStock);
            }
        }
        
        return savedOrder;
    }
    
    @Transactional
    public Order updateOrder(Long id, Order orderDetails) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + id));
        
        order.setStatus(orderDetails.getStatus());
        order.setTotalAmount(orderDetails.getTotalAmount());
        
        return orderRepository.save(order);
    }
    
    @Transactional
    public void deleteOrder(Long id) {
        orderRepository.deleteById(id);
    }
}
