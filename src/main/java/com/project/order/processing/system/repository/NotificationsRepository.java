package com.project.order.processing.system.repository;


import com.project.order.processing.system.entity.NotificationsEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationsRepository extends JpaRepository<NotificationsEntity, Long> {
    List<NotificationsEntity> findById(String id);
}
