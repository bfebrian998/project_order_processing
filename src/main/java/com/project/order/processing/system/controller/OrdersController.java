package com.project.order.processing.system.controller;


import com.project.order.processing.system.dto.request.CreateOrderRequest;
import com.project.order.processing.system.dto.response.OrderCreateResponse;
import com.project.order.processing.system.service.OrdersService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class OrdersController {

    private final OrdersService orderService;

    public OrdersController(OrdersService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/orders")
    public ResponseEntity<Long> createOrder(@RequestBody CreateOrderRequest request) {
        Long res = orderService.createOrder(request);
        return ResponseEntity.status(201).body(res);
    }
}
