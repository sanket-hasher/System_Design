package com.design.orderprocessing.kafka;

import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.design.orderprocessing.model.Order;
import com.design.orderprocessing.repository.OrderRepository;

@Component
public class OrderConsumer {

    @Autowired
    private  OrderRepository repo;
    @Autowired
    private  RedisTemplate<String,String> redis;

    @KafkaListener(topics="orders-topic", groupId="order-group", concurrency = "3")
    public void process(Order order) throws InterruptedException {

        // distributed lock
        String lockKey = "lock:"+order.getId();
        Boolean locked = redis.opsForValue().setIfAbsent(lockKey,"1",10, TimeUnit.SECONDS);

        if(Boolean.FALSE.equals(locked)) return;

        order.setStatus("PROCESSING");
        repo.save(order);

        Thread.sleep(3000); // simulate heavy task

        order.setStatus("COMPLETED");
        repo.save(order);

        redis.opsForValue().set("order:"+order.getId(), "COMPLETED");
    }
}
