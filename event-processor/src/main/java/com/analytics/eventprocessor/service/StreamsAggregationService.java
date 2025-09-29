package com.analytics.eventprocessor.service;

import com.analytics.eventprocessor.entity.PageViewAggregation;
import com.analytics.eventprocessor.repository.PageViewAggregationRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.kstream.Consumed;
import org.apache.kafka.streams.kstream.KStream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class StreamsAggregationService {

    private static final Logger logger = LoggerFactory.getLogger(StreamsAggregationService.class);
    
    private final PageViewAggregationRepository aggregationRepository;
    private final ObjectMapper objectMapper;

    public StreamsAggregationService(PageViewAggregationRepository aggregationRepository) {
        this.aggregationRepository = aggregationRepository;
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
    }

    @org.springframework.beans.factory.annotation.Autowired
    public void buildPipeline(StreamsBuilder streamsBuilder) {
        KStream<String, String> stream = streamsBuilder.stream("user-events", 
            Consumed.with(Serdes.String(), Serdes.String()));

        // Process page_view events for aggregation - using JsonNode for flexibility
        stream.filter((key, value) -> {
            try {
                JsonNode jsonNode = objectMapper.readTree(value);
                JsonNode eventTypeNode = jsonNode.get("eventType");
                return eventTypeNode != null && "page_view".equals(eventTypeNode.asText());
            } catch (Exception e) {
                logger.error("Error parsing event for filtering: {}", value, e);
                return false;
            }
        }).foreach((key, value) -> {
            try {
                JsonNode jsonNode = objectMapper.readTree(value);
                aggregatePageView(jsonNode);
            } catch (Exception e) {
                logger.error("Error processing event for aggregation: {}", value, e);
            }
        });
    }

    @Transactional
    private void aggregatePageView(JsonNode jsonNode) {
        try {
            // Extract fields with null safety
            String pageUrl = getTextField(jsonNode, "pageUrl");
            LocalDateTime timestamp = getTimestampField(jsonNode, "timestamp");
            
            if (pageUrl == null || timestamp == null) {
                logger.warn("Skipping aggregation - missing pageUrl or timestamp: {}", jsonNode);
                return;
            }

            // Round timestamp to the start of the minute
            LocalDateTime timeWindow = timestamp.withSecond(0).withNano(0);
            
            logger.debug("Looking for aggregation for {} at {}", pageUrl, timeWindow);
            
            // Use a transactional approach with find-and-save
            Optional<PageViewAggregation> existingAggregation = 
                aggregationRepository.findByTimeWindowAndPageUrl(timeWindow, pageUrl);
            
            if (existingAggregation.isPresent()) {
                // Increment existing count
                PageViewAggregation aggregation = existingAggregation.get();
                long newCount = aggregation.getViewCount() + 1;
                aggregation.setViewCount(newCount);
                aggregation.setLastUpdated(LocalDateTime.now());
                
                PageViewAggregation saved = aggregationRepository.save(aggregation);
                logger.info("📊 Incremented page view count for {} at {} to {} (saved ID: {})", 
                    pageUrl, timeWindow, newCount, saved.getId());
            } else {
                // Create new aggregation
                PageViewAggregation newAggregation = new PageViewAggregation(timeWindow, pageUrl, 1L);
                PageViewAggregation saved = aggregationRepository.save(newAggregation);
                logger.info("📊 Created new page view aggregation for {} at {} (ID: {})", 
                    pageUrl, timeWindow, saved.getId());
            }
            
            // Force flush to see if data is actually persisted
            aggregationRepository.flush();
            logger.info("✅ Flushed changes to database");
            
        } catch (Exception e) {
            logger.error("Error aggregating page view: {}", jsonNode, e);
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
}