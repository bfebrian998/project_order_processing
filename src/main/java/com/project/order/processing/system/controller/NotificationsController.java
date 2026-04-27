package com.project.order.processing.system.controller;

import com.project.order.processing.system.entity.NotificationsEntity;
import com.project.order.processing.system.service.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class NotificationsController {

    private final NotificationService notificationService;

    public NotificationsController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping("/notifications/findById/{id}")
    public  ResponseEntity<List<NotificationsEntity>> getAllNotifications(@PathVariable Long id) {
        List<NotificationsEntity> res = notificationService.getByiD(id);
        return ResponseEntity.status(200).body(res);
    }
}
