package com.project.order.processing.system.service;

import com.project.order.processing.system.config.RabbitConfig;
import com.project.order.processing.system.dto.request.OrderCreateEventRequest;
import com.project.order.processing.system.entity.NotificationsEntity;
import com.project.order.processing.system.repository.NotificationsRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import com.rabbitmq.client.Channel;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationsRepository notificationsRepository;

    @RabbitListener(queues = RabbitConfig.NOTIFICATION_QUEUE, ackMode = "MANUAL")
    public void handleNotification(OrderCreateEventRequest event, Message message, Channel channel) throws Exception {
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        log.info("Start Received notification event: orderId={}", event.getOrderId());

        try {
            String status = message.getMessageProperties().getReceivedRoutingKey();
            String msg = status.contains("paid")
                    ? "Order #" + event.getOrderId() + " berhasil dibayar"
                    : "Order #" + event.getOrderId() + " gagal diproses";

            NotificationsEntity notif = NotificationsEntity.builder()
                    .userId(event.getUserId())
                    .message(msg)
                    .isRead(false)
                    .createdAt(LocalDateTime.now())
                    .build();

            notificationsRepository.save(notif);
            log.info("Notification saved: {}", msg);

            channel.basicAck(deliveryTag, false);

        } catch (Exception e) {
            log.error("Gagal simpan notifikasi: {}", e.getMessage());
            channel.basicNack(deliveryTag, false, false);
        }
    }

    public List<NotificationsEntity> getByiD(Long id) {
        Optional<NotificationsEntity> res = notificationsRepository.findById(id);
        return res.map(List::of).orElseGet(List::of);
    }
}
