package com.example.notificationsystem.adapter.persistence.jpa.repository;

import com.example.notificationsystem.adapter.persistence.jpa.entity.NotificationLogEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationLogJpaRepository extends JpaRepository<NotificationLogEntity, Long> {
}
