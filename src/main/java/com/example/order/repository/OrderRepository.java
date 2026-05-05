package com.example.order.repository;

import com.example.order.model.Order;
import org.springframework.stereotype.Repository;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Repository
public class OrderRepository {

    private final Map<String, Order> orderMap = new ConcurrentHashMap<>();

    public void save(Order order) {
        orderMap.put(order.getOrderId(), order);
    }

    public Optional<Order> findById(String orderId) {
        return Optional.ofNullable(orderMap.get(orderId));
    }

    public List<Order> findByCustomerId(String customerId) {
        return orderMap.values()
                .stream()
                .filter(o -> o.getCustomerId().equals(customerId))
                .collect(Collectors.toList());
    }
}