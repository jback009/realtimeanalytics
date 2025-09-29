package com.analytics.eventprocessor.repository;

import com.analytics.eventprocessor.entity.UserEventEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserEventRepository extends JpaRepository<UserEventEntity, Long> {
    // Basic CRUD operations are provided by JpaRepository
    // We can add custom query methods here later if needed
}