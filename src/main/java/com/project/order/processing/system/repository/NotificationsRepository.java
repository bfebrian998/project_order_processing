package com.project.order.processing.system.repository;


import com.project.order.processing.system.entity.NofiticationsEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NotificationsRepository extends JpaRepository<NofiticationsEntity, Long> {
}
