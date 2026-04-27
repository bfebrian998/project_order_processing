package com.project.order.processing.system.service;

import com.project.order.processing.system.config.RabbitConfig;
import com.project.order.processing.system.dto.request.OrderCreateEventRequest;
import com.project.order.processing.system.entity.OrdersEntity;
import com.project.order.processing.system.repository.OrderItemsRepository;
import com.project.order.processing.system.repository.OrdersRepository;
import com.project.order.processing.system.repository.ProductsRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import com.rabbitmq.client.Channel;
import jakarta.transaction.Transactional;
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderProcessorService {

    private final OrdersRepository ordersRepository;
    private final OrderItemsRepository orderItemsRepository;
    private final ProductsRepository productsRepository;
    private final RabbitTemplate rabbitTemplate;

    @Transactional
    @RabbitListener(queues = RabbitConfig.ORDER_CREATED_QUEUE, ackMode = "MANUAL")
    public void processOrder(OrderCreateEventRequest event, Message message, Channel channel) throws Exception {
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        log.info("Start Received order.created event: orderId={}", event.getOrderId());

        try {
            OrdersEntity order = ordersRepository.findById(event.getOrderId())
                    .orElseThrow(() -> new RuntimeException("Order not found: " + event.getOrderId()));

            // Kurangi stock tiap item
            orderItemsRepository.findByOrderId(order.getId()).forEach(item -> {
                var product = item.getProduct();
                int newStock = product.getStock() - item.getQuantity();
                if (newStock < 0) throw new RuntimeException("Insufficient stock for: " + product.getName());
                product.setStock(newStock);
                productsRepository.save(product);
            });

            // Update status PAID
            order.setStatus("PAID");
            ordersRepository.save(order);

            // Publish order.paid
            rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.ROUTING_PAID, event);
            log.info("Order {} berhasil diproses → PAID", event.getOrderId());

            channel.basicAck(deliveryTag, false);

        } catch (Exception e) {
            log.error("failed proces order {}: {}", event.getOrderId(), e.getMessage());

            try {
                // Update status FAILED
                ordersRepository.findById(event.getOrderId()).ifPresent(order -> {
                    order.setStatus("FAILED");
                    ordersRepository.save(order);
                });

                // Publish order.failed
                rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.ROUTING_FAILED, event);
                log.info("Published order.failed for orderId={}", event.getOrderId());
            } catch (Exception ex) {
                log.error("Gagal publish order.failed: {}", ex.getMessage());
            }

            channel.basicNack(deliveryTag, false, false);
        }
    }

}
