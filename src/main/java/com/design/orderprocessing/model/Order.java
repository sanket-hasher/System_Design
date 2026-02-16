package com.design.orderprocessing.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;



@Data
@Document(collection="orders")
@AllArgsConstructor
@NoArgsConstructor
public class Order {
    @Id
    private String id;
    private String item;
    private int quantity;
    private String status; // CREATED, PROCESSING, COMPLETED

    @Version
    private Long version;
}
