package com.analytics.eventproducer;

import com.analytics.eventproducer.service.RateLimitService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

@RestController
public class EventController {

    private final KafkaTemplate<String, UserEvent> kafkaTemplate;
    private final RateLimitService rateLimitService;

    // Kafka topic name
    private static final String TOPIC = "user-events";

    // Constructor injection
    public EventController(KafkaTemplate<String, UserEvent> kafkaTemplate,
                          RateLimitService rateLimitService) {
        this.kafkaTemplate = kafkaTemplate;
        this.rateLimitService = rateLimitService;
    }

    @PostMapping("/api/event")
    public ResponseEntity<ApiResponse> publishEvent(@RequestBody UserEvent userEvent) {
        try {
            // Rate limiting by user ID
            String rateLimitKey = userEvent.getUserId() != null ? userEvent.getUserId() : "anonymous";
            
            if (!rateLimitService.allowRequest(rateLimitKey)) {
                long remainingTokens = rateLimitService.getRemainingTokens(rateLimitKey);
                System.out.println("Rate limit exceeded for user: " + rateLimitKey + " - Remaining tokens: " + remainingTokens);
                return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body(new ApiResponse("error", 
                          "Rate limit exceeded. Try again later. Remaining tokens: " + remainingTokens));
            }

            // Set the timestamp to now if not provided
            if (userEvent.getTimestamp() == null) {
                userEvent.setTimestamp(LocalDateTime.now());
            }
            
            // Set default event type if not provided
            if (userEvent.getEventType() == null) {
                userEvent.setEventType("page_view");
            }

            // Sanitize the input
            userEvent.sanitize();

            // Validate the event
            List<String> validationErrors = userEvent.validate();
            if (!validationErrors.isEmpty()) {
                System.out.println("Validation failed for event: " + userEvent + " - Errors: " + validationErrors);
                return ResponseEntity.badRequest()
                    .body(new ApiResponse("error", "Validation failed: " + String.join(", ", validationErrors)));
            }

            // Send the event to the Kafka topic
            kafkaTemplate.send(TOPIC, userEvent.getUserId(), userEvent);

            System.out.println("Produced event: " + userEvent);
            return ResponseEntity.ok()
                .body(new ApiResponse("success", "Event received and queued for processing"));
                
        } catch (Exception e) {
            System.out.println("Error processing event: " + e.getMessage());
            return ResponseEntity.internalServerError()
                .body(new ApiResponse("error", "Internal server error"));
        }
    }

    // Response wrapper class
    public static class ApiResponse {
        private String status;
        private String message;

        public ApiResponse(String status, String message) {
            this.status = status;
            this.message = message;
        }

        public String getStatus() {
            return status;
        }

        public String getMessage() {
            return message;
        }
    }
}