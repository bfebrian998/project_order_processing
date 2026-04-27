package com.project.order.processing.system;


import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RabbitTest {
    private final RabbitTemplate rabbitTemplate;

    @PostConstruct
    public void test() {
        System.out.println("RabbitTemplate loaded: " + rabbitTemplate);
    }
}
