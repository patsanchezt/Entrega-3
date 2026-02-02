package com.example.tiendaropa.api.service;

import com.example.tiendaropa.api.entity.OrderItem;
import com.example.tiendaropa.api.repository.OrderItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OrderItemService {
    
    private final OrderItemRepository orderItemRepository;
    
    public List<OrderItem> getAllOrderItems() {
        return orderItemRepository.findAll();
    }
    
    public Optional<OrderItem> getOrderItemById(Long id) {
        return orderItemRepository.findById(id);
    }
    
    public List<OrderItem> getOrderItemsByOrderId(Long orderId) {
        return orderItemRepository.findByOrderId(orderId);
    }
    
    @Transactional
    public OrderItem createOrderItem(OrderItem orderItem) {
        return orderItemRepository.save(orderItem);
    }
    
    @Transactional
    public OrderItem updateOrderItem(Long id, OrderItem itemDetails) {
        OrderItem orderItem = orderItemRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("OrderItem not found with id: " + id));
        
        orderItem.setQuantity(itemDetails.getQuantity());
        orderItem.setPriceAtPurchase(itemDetails.getPriceAtPurchase());
        
        return orderItemRepository.save(orderItem);
    }
    
    @Transactional
    public void deleteOrderItem(Long id) {
        orderItemRepository.deleteById(id);
    }
}
