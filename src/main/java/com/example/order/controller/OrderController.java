package com.example.order.controller;

import com.example.order.dto.OrderRequest;
import com.example.order.dto.OrderResponse;
import com.example.order.model.Order;
import com.example.order.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService service;

    public OrderController(OrderService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse create(@Valid @RequestBody OrderRequest request) {
        Order order = service.createOrder(request);
        return new OrderResponse(order.getOrderId(), "CREATED");
    }

    @GetMapping("/{id}")
    public Order getById(@PathVariable String id) {
        return service.getOrderById(id);
    }

    @GetMapping
    public List<Order> getByCustomer(@RequestParam String customerId) {
        return service.getOrdersByCustomer(customerId);
    }
}