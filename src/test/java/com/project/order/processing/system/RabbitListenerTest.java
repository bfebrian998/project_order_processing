package com.project.order.processing.system;


import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class RabbitListenerTest {

    @RabbitListener(queues = "order.created.queue")
    public void listen(String message) {
        System.out.println("🔥 MESSAGE RECEIVED: " + message);
    }
}
