package com.example.order.service;

import com.example.order.dto.OrderRequest;
import com.example.order.model.Order;
import com.example.order.repository.OrderRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import java.io.File;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepository repo;

    public OrderService(OrderRepository repo) {
        this.repo = repo;
    }

    public Order createOrder(OrderRequest request) {

        Order order = new Order();
        order.setOrderId(UUID.randomUUID().toString());
        order.setCustomerId(request.getCustomerId());
        order.setProduct(request.getProduct());
        order.setAmount(request.getAmount());
        order.setCreatedAt(LocalDateTime.now());

        repo.save(order);

        try {
            File dir = new File("input/orders");
            dir.mkdirs();

            ObjectMapper mapper = new ObjectMapper();
            mapper.findAndRegisterModules(); // 🔥 FIX

            mapper.writeValue(
                new File(dir, "order-" + order.getOrderId() + ".json"),
                order
            );

        } catch (Exception e) {
            e.printStackTrace();
        }

        return order;
    }

    public Order getOrderById(String id) {
        return repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));
    }

    public List<Order> getOrdersByCustomer(String customerId) {
        return repo.findByCustomerId(customerId);
    }
}