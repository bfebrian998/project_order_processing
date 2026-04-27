package com.project.order.processing.system;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;


@Component
@RequiredArgsConstructor
public class RabbitStartupTest {

    private final RabbitTemplate rabbitTemplate;

    @PostConstruct
    public void init() {
        System.out.println("🔥 RabbitMQ CONNECT TEST");

        rabbitTemplate.convertAndSend("order.ex", "test.key", "HELLO");
    }


}
