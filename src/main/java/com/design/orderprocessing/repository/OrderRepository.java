package com.design.orderprocessing.repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.design.orderprocessing.model.Order;

public interface OrderRepository extends MongoRepository<Order,String> {}

