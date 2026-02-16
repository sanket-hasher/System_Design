package com.design.orderprocessing.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import com.design.orderprocessing.kafka.OrderProducer;
import com.design.orderprocessing.model.Order;
import com.design.orderprocessing.repository.OrderRepository;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@CacheConfig(cacheNames = "orders") 
public class OrderService {

    @Autowired
    private OrderRepository repo;
    
    @Autowired
    private OrderProducer producer;

    public Order create(Order order) {
        try {
            order.setStatus("CREATED");
            Order saved = repo.save(order);
            // Non-blocking Kafka send
            producer.send(saved);
            return saved;
        } catch (Exception e) {
            log.error("Error creating order: {}", e.getMessage());
            throw new RuntimeException("Database or Messaging failure during creation");
        }
    }

    @Cacheable(key = "#id")
    public String status(String id) {
        log.info("Fetching status for ID: {} from Database", id);
        return repo.findById(id)
                   .map(Order::getStatus)
                   .orElseThrow(() -> new RuntimeException("Order ID " + id + " not found"));
    }

    @CachePut(key = "#id")
    public String update(String id, Order order) {
        try {
            Order existingOrder = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Cannot update: Order not found"));
            
            existingOrder.setItem(order.getItem());
            existingOrder.setQuantity(order.getQuantity());
            existingOrder.setStatus(order.getStatus());
            
            Order updated = repo.save(existingOrder);
            producer.send(updated);
            return updated.getStatus(); // Return status to match @Cacheable type
        } catch (Exception e) {
            log.error("Update failed: {}", e.getMessage());
            throw new RuntimeException("Concurrency or Database error during update");
        }
    }

    @CacheEvict(key = "#id")
    public void delete(String id) {
        if (!repo.existsById(id)) {
            throw new RuntimeException("Cannot delete: Order not found");
        }
        repo.deleteById(id);
    }
}