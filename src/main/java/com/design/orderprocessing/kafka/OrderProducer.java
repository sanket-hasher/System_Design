package com.design.orderprocessing.kafka;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.design.orderprocessing.model.Order;



@Service
public class OrderProducer {

    @Autowired
    private  KafkaTemplate<String, Order> kafkaTemplate;

    public void send(Order order){
        kafkaTemplate.send("orders-topic", order);
    }
}

