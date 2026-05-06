package com.example.notificationsystem.adapter.persistence.jpa;

import com.example.notificationsystem.adapter.persistence.jpa.entity.NotificationLogEntity;
import com.example.notificationsystem.adapter.persistence.jpa.repository.NotificationLogJpaRepository;
import com.example.notificationsystem.application.domain.enums.Category;
import com.example.notificationsystem.application.domain.enums.NotificationChannel;
import com.example.notificationsystem.application.domain.model.NotificationLog;
import com.example.notificationsystem.application.port.NotificationLogRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Profile("dev")
public class JpaNotificationLogRepository implements NotificationLogRepository {

    private final NotificationLogJpaRepository repository;

    public JpaNotificationLogRepository(NotificationLogJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public void save(NotificationLog notificationLog) {
        repository.save(toEntity(notificationLog));
    }

    @Override
    public List<NotificationLog> findAllNewestFirst(int page, int size) {
        return repository.findAll(PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")))
                .stream()
                .map(this::toDomain)
                .toList();
    }

    private NotificationLogEntity toEntity(NotificationLog log) {
        return new NotificationLogEntity(
                log.requestId(),
                log.userId(),
                log.userName(),
                log.category().name(),
                log.channel().name(),
                log.message(),
                log.timestamp(),
                log.success(),
                log.failureReason()
        );
    }

    private NotificationLog toDomain(NotificationLogEntity entity) {
        return new NotificationLog(
                entity.getRequestId(),
                entity.getUserId(),
                entity.getUserName(),
                Category.valueOf(entity.getCategory()),
                NotificationChannel.valueOf(entity.getChannel()),
                entity.getMessage(),
                entity.getCreatedAt(),
                entity.isSuccess(),
                entity.getFailureReason()
        );
    }
}
