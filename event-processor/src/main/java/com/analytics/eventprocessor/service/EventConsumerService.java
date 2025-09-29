package com.analytics.eventprocessor.service;

import java.time.LocalDateTime;
import com.analytics.eventprocessor.entity.UserEventEntity;
import com.analytics.eventprocessor.repository.UserEventRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class EventConsumerService {

    private static final Logger logger = LoggerFactory.getLogger(EventConsumerService.class);
    
    private final ObjectMapper objectMapper;
    private final UserEventRepository userEventRepository;

    public EventConsumerService(UserEventRepository userEventRepository) {
        this.userEventRepository = userEventRepository;
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
    }

    @KafkaListener(topics = "user-events", groupId = "event-processor-group")
    public void consume(String message) {
        logger.info("📨 Received message: {}", message);
        
        try {
            // Parse as raw JSON node instead of strict class
            JsonNode jsonNode = objectMapper.readTree(message);
            
            // Extract fields with null safety
            String userId = getTextField(jsonNode, "userId");
            String eventType = getTextField(jsonNode, "eventType");
            String pageUrl = getTextField(jsonNode, "pageUrl");
            LocalDateTime timestamp = getTimestampField(jsonNode, "timestamp");
            
            // Validate required fields
            validateUserEvent(userId, pageUrl, timestamp);
            
            // Convert to entity and save to database
            UserEventEntity entity = new UserEventEntity(
                userId,
                eventType, 
                pageUrl,
                timestamp
            );
            
            UserEventEntity savedEntity = userEventRepository.save(entity);
            logger.info("✅ Event saved to database - id: {}, userId: {}", 
                savedEntity.getId(), savedEntity.getUserId());
            
        } catch (Exception e) {
            logger.error("❌ FAILED to process message: {}", e.getMessage());
            
            // Add debug logging
            logger.info("🔄 About to throw exception to trigger DLQ - message: {}", message);
            
            // THIS IS THE KEY FIX - RE-THROW to trigger retry mechanism
            throw new RuntimeException("Retry this message: " + e.getMessage(), e);
        }
    } 
    
    private String getTextField(JsonNode jsonNode, String fieldName) {
        JsonNode field = jsonNode.get(fieldName);
        return field != null && !field.isNull() ? field.asText() : null;
    }
    
    private LocalDateTime getTimestampField(JsonNode jsonNode, String fieldName) {
        JsonNode field = jsonNode.get(fieldName);
        if (field == null || field.isNull()) {
            return null;
        }
        
        // Handle both string and array timestamp formats
        if (field.isTextual()) {
            return LocalDateTime.parse(field.asText());
        } else if (field.isArray()) {
            // Handle array format: [2024,1,15,10,30]
            return LocalDateTime.of(
                field.get(0).asInt(),
                field.get(1).asInt(), 
                field.get(2).asInt(),
                field.get(3).asInt(),
                field.get(4).asInt()
            );
        }
        return null;
    }
    
    private void validateUserEvent(String userId, String pageUrl, LocalDateTime timestamp) {
        if (userId == null || userId.trim().isEmpty()) {
            throw new IllegalArgumentException("User ID cannot be null or empty");
        }
        if (pageUrl == null || pageUrl.trim().isEmpty()) {
            throw new IllegalArgumentException("Page URL cannot be null or empty");
        }
        if (timestamp == null) {
            throw new IllegalArgumentException("Timestamp cannot be null");
        }
    }
}