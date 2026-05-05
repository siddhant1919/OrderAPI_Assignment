package com.example.order.service;

import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.model.dataformat.JsonLibrary;
import org.springframework.stereotype.Component;

import com.example.order.model.Order;

@Component
public class QueueConsumer extends RouteBuilder {

    @Override
    public void configure() {

        from("activemq:queue:ORDER.CREATED.QUEUE")
            .routeId("queue-consumer")
            .unmarshal().json(JsonLibrary.Jackson, Order.class)

            .log("Order processed | OrderId=${body.orderId} | CustomerId=${body.customerId} | Amount=${body.amount}");
    }
}
