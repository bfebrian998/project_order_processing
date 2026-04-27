package com.project.order.processing.system.messaging.producer;

import com.project.order.processing.system.dto.request.OrderCreateEventRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
public class OrderProducer {

    private final RabbitTemplate rabbitTemplate;

    public OrderProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void sendOrderCreated(OrderCreateEventRequest event) {
        rabbitTemplate.convertAndSend(
                "order.ex",
                "order.created",
                event
        );
    }
}
