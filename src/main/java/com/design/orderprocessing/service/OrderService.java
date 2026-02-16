package com.design.orderprocessing.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import com.design.orderprocessing.kafka.OrderProducer;
import com.design.orderprocessing.model.Order;
import com.design.orderprocessing.repository.OrderRepository;

@Service
public class OrderService {

    @Autowired
    private  OrderRepository repo;
    @Autowired
    private  RedisTemplate<String,String> redis;
    @Autowired
    private  OrderProducer producer;

    public Order create(Order order){
        order.setStatus("CREATED");
        repo.save(order);

        producer.send(order);

        redis.opsForValue().set("order:"+order.getId(),"CREATED");
        return order;
    }

    public String status(String id){
        String cached = redis.opsForValue().get("order:"+id);
        if(cached != null) return "From Cache: "+cached;

        return repo.findById(id).map(Order::getStatus).orElse("NOT FOUND");
    }
}
