package com.project.order.processing.system.config;

import jakarta.annotation.PostConstruct;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;

@Configuration
@EnableRabbit
public class RabbitConfig {

    public static final String EXCHANGE = "order.ex";

    public static final String ORDER_CREATED_QUEUE = "order.created.queue";
    public static final String ORDER_PROCESSED_QUEUE = "order.processed.queue";
    public static final String NOTIFICATION_QUEUE = "notification.queue";

    public static final String ROUTING_CREATED = "order.created";
    public static final String ROUTING_PAID = "order.paid";
    public static final String ROUTING_FAILED = "order.failed";

    // ===== EXCHANGE =====
    @Bean
    public TopicExchange exchange() {
        return new TopicExchange(EXCHANGE);
    }

    // ===== QUEUES =====
    @Bean
    public Queue orderCreatedQueue() {
        return new Queue(ORDER_CREATED_QUEUE, true);
    }

    @Bean
    public Queue orderProcessedQueue() {
        return new Queue(ORDER_PROCESSED_QUEUE, true);
    }

    @Bean
    public Queue notificationQueue() {
        return new Queue(NOTIFICATION_QUEUE, true);
    }

    // ===== BINDINGS =====
    @Bean
    public Binding bindingCreated(Queue orderCreatedQueue, TopicExchange exchange) {
        return BindingBuilder.bind(orderCreatedQueue).to(exchange).with(ROUTING_CREATED);
    }

    @Bean
    public Binding bindingPaid(Queue orderProcessedQueue, TopicExchange exchange) {
        return BindingBuilder.bind(orderProcessedQueue).to(exchange).with(ROUTING_PAID);
    }

    @Bean
    public Binding bindingFailed(Queue orderProcessedQueue, TopicExchange exchange) {
        return BindingBuilder.bind(orderProcessedQueue).to(exchange).with(ROUTING_FAILED);
    }

    @Bean
    public Binding bindingNotificationPaid(Queue notificationQueue, TopicExchange exchange) {
        return BindingBuilder.bind(notificationQueue).to(exchange).with(ROUTING_PAID);
    }

    @Bean
    public Binding bindingNotificationFailed(Queue notificationQueue, TopicExchange exchange) {
        return BindingBuilder.bind(notificationQueue).to(exchange).with(ROUTING_FAILED);
    }

    // ===== ADMIN & TEMPLATE =====
    @Bean
    public RabbitAdmin rabbitAdmin(ConnectionFactory connectionFactory) {
        RabbitAdmin admin = new RabbitAdmin(connectionFactory);
        admin.setAutoStartup(true);
        return admin;
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory, MessageConverter messageConverter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter);
        return template;
    }

    @Bean
    public ApplicationRunner initRabbit(RabbitAdmin rabbitAdmin,
                                        TopicExchange exchange,
                                        Queue orderCreatedQueue,
                                        Queue orderProcessedQueue,
                                        Queue notificationQueue) {
        return args -> {
            rabbitAdmin.declareExchange(exchange);
            rabbitAdmin.declareQueue(orderCreatedQueue);
            rabbitAdmin.declareQueue(orderProcessedQueue);
            rabbitAdmin.declareQueue(notificationQueue);
            System.out.println("✅ RabbitMQ queues & exchange declared!");
        };
    }

    @Bean
    public MessageConverter messageConverter() {
        return new JacksonJsonMessageConverter();
    }
    @PostConstruct
    public void test() {
        System.out.println("🔥 RabbitConfig ACTIVE");
    }
}