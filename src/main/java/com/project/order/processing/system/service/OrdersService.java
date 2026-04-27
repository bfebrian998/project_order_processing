package com.project.order.processing.system.service;


import com.project.order.processing.system.dto.request.CreateOrderRequest;
import com.project.order.processing.system.dto.request.OrderCreateEventRequest;
import com.project.order.processing.system.dto.request.OrderItemsRequest;
import com.project.order.processing.system.dto.response.OrderCreateResponse;
import com.project.order.processing.system.entity.OrderItemsEntity;
import com.project.order.processing.system.entity.OrdersEntity;
import com.project.order.processing.system.entity.ProductsEntity;
import com.project.order.processing.system.messaging.producer.OrderProducer;
import com.project.order.processing.system.repository.OrderItemsRepository;
import com.project.order.processing.system.repository.OrdersRepository;
import com.project.order.processing.system.repository.ProductsRepository;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class OrdersService {
    private final OrdersRepository ordersRepository;
    private final OrderItemsRepository orderItemsRepository;
    private final ProductsRepository productsRepository;
    private final OrderProducer orderProducer;

    public OrdersService(OrdersRepository ordersRepository, OrderItemsRepository orderItemsRepository, ProductsRepository productsRepository, OrderProducer orderProducer) {
        this.ordersRepository = ordersRepository;
        this.orderItemsRepository = orderItemsRepository;
        this.productsRepository = productsRepository;
        this.orderProducer = orderProducer;
    }

    public Long createOrder(CreateOrderRequest request) {
        BigDecimal total = BigDecimal.ZERO;
        List<ProductsEntity> products = new ArrayList<>();
        OrdersEntity order = new OrdersEntity();
        OrderCreateResponse response = new OrderCreateResponse();
        try {
            log.info("Start Creating order for request : {}", request);

            if (request.getItems() == null || request.getItems().isEmpty()) {
                throw new IllegalArgumentException("Order must contain at least one item.");
            }

            for (OrderItemsRequest item : request.getItems()) {

                if (item.getQuantity() == null || item.getQuantity() <= 0) {
                    throw new RuntimeException("Quantity must be greater than 0");
                }

                ProductsEntity product = productsRepository.findById(item.getProductId())
                        .orElseThrow(() -> new RuntimeException("Product not found"));

                if (product.getStock() < item.getQuantity()) {
                    throw new RuntimeException("Stock not enough for product: " + product.getName());
                }

                products.add(product);
            }

            //save data to order db
            order =this.saveDbOrder(request);

            for (int i = 0; i < request.getItems().size(); i++) {
                // log save in table order_items
                log.info("Start saving order item to database");

                OrderItemsRequest item = request.getItems().get(i);
                ProductsEntity product = products.get(i);

                BigDecimal price = product.getPrice();
                BigDecimal subTotal = price.multiply(BigDecimal.valueOf(item.getQuantity()));

                total = total.add(subTotal);

                OrderItemsEntity orderItem = OrderItemsEntity.builder()
                        .order(order)
                        .product(product)
                        .quantity(item.getQuantity())
                        .price(price)
                        .build();
                // save in order_items table
                orderItemsRepository.save(orderItem);
            }
            //save order data
            order.setTotalAmount(total);
            ordersRepository.save(order);
            //send order created event
            this.sendOrderCreatedEvent(order);
            //set response
            response = this.setResponse(order);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return response.getOrderId();
    }

    private OrdersEntity saveDbOrder(CreateOrderRequest request) {
        log.info("Start saving order to database");
         OrdersEntity order = this.setOrderEntity(request);
        return ordersRepository.save(order);
    }

    private OrdersEntity setOrderEntity(CreateOrderRequest request) {
        OrdersEntity order = new OrdersEntity();
        order.setUserId(request.getUserId());
        order.setStatus("PENDING");
        order.setTotalAmount(BigDecimal.ZERO);
        order.setCreatedAt(LocalDateTime.now());
        return order;
    }

    private void sendOrderCreatedEvent(OrdersEntity order) {
        log.info("Start sending order created event to message queue");
        try {
            OrderCreateEventRequest event = OrderCreateEventRequest.builder()
                    .orderId(order.getId())
                    .userId(order.getUserId())
                    .build();
            orderProducer.sendOrderCreated(event);
        } catch (Exception e) {
            log.error("Failed to send order created event: {}", e.getMessage());
        }
    }

    private OrderCreateResponse setResponse (OrdersEntity order) {
        return OrderCreateResponse.builder()
        .orderId(order.getId())
        .userId(order.getUserId())
        .build();
    }

    public OrdersEntity findById(Long id) {
        return ordersRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + id));
    }
}
