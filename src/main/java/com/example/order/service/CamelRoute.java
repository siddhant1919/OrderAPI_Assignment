package com.example.order.service;

import org.springframework.stereotype.Component;

import com.example.order.model.Order;

import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.model.dataformat.JsonLibrary;

@Component
public class CamelRoute extends RouteBuilder {

    @Override
    public void configure() {

        from("file:input/orders?noop=true")
            .routeId("file-to-queue")
            .log("Processing file: ${header.CamelFileName}")

            .unmarshal().json(JsonLibrary.Jackson, Order.class)

            .choice()
                .when(simple("${body.orderId} != null && ${body.customerId} != null && ${body.amount} > 0"))
                    .to("activemq:queue:ORDER.CREATED.QUEUE")
                    .log("Sent to queue: ${body.orderId}")
                .otherwise()
                    .to("file:error/orders")
                    .log("Invalid order moved to error folder");
    }
}