package com.design.orderprocessing.kafka;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CachePut;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import com.design.orderprocessing.model.Order;
import com.design.orderprocessing.repository.OrderRepository;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class OrderConsumer {

    @Autowired
    private OrderRepository repo;

    @KafkaListener(topics = "orders-topic", groupId = "order-group")
    @CachePut(cacheNames = "orders", key = "#order.id") // Updates Redis cache when processing completes
    public String process(Order order) throws InterruptedException {
        
        /* TEMPLATE CODE (Distributed Lock):
           Boolean locked = redis.opsForValue().setIfAbsent("lock:" + order.getId(), "1", 10, TimeUnit.SECONDS);
           if(Boolean.FALSE.equals(locked)) return;
        */

        log.info("Kafka Event: Processing order {}", order.getId());
        
        order.setStatus("PROCESSING");
        repo.save(order);

        Thread.sleep(3000); // Simulate analytics/background task

        order.setStatus("COMPLETED");
        Order finalOrder = repo.save(order);
        
        return finalOrder.getStatus(); // Updated status is automatically saved to Redis via @CachePut
    }
}