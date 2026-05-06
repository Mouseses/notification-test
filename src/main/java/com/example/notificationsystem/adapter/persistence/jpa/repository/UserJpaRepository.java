package com.example.notificationsystem.adapter.persistence.jpa.repository;

import com.example.notificationsystem.adapter.persistence.jpa.entity.UserEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface UserJpaRepository extends JpaRepository<UserEntity, Long> {

    @EntityGraph(attributePaths = {"subscribedCategories", "notificationChannels"})
    @Query("select distinct user from UserEntity user join user.subscribedCategories category where user.active = true and category = :category")
    List<UserEntity> findActiveBySubscribedCategory(@Param("category") String category);
}
