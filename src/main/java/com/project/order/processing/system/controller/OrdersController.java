package com.project.order.processing.system.controller;


import com.project.order.processing.system.dto.request.CreateOrderRequest;
import com.project.order.processing.system.dto.response.OrderCreateResponse;
import com.project.order.processing.system.entity.OrdersEntity;
import com.project.order.processing.system.service.OrdersService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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
        return ResponseEntity.status(200).body(res);
    }

    @GetMapping("/orders/{id}")
    public ResponseEntity<OrdersEntity> getById(@PathVariable Long id) {
        OrdersEntity res = orderService.findById(id);
        return ResponseEntity.status(200).body(res);
    }
}
