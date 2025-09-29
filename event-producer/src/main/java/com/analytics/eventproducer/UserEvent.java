package com.analytics.eventproducer;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class UserEvent {
    private String userId;
    private String eventType; // e.g., "page_view", "button_click"
    private String pageUrl;
    private LocalDateTime timestamp;

    // Default constructor (required by Jackson for JSON deserialization)
    public UserEvent() {
    }

    // Constructor with parameters
    public UserEvent(String userId, String eventType, String pageUrl, LocalDateTime timestamp) {
        this.userId = userId;
        this.eventType = eventType;
        this.pageUrl = pageUrl;
        this.timestamp = timestamp;
    }

    // Getters and Setters (required for serialization/deserialization)
    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public String getPageUrl() {
        return pageUrl;
    }

    public void setPageUrl(String pageUrl) {
        this.pageUrl = pageUrl;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    // Sanitization method to clean input data
    public void sanitize() {
        if (this.userId != null) {
            this.userId = this.userId.trim().replaceAll("[\\r\\n\\t]", "");
        }
        if (this.eventType != null) {
            this.eventType = this.eventType.trim().toLowerCase();
        }
        if (this.pageUrl != null) {
            this.pageUrl = this.pageUrl.trim();
            // Ensure pageUrl starts with slash
            if (!this.pageUrl.startsWith("/")) {
                this.pageUrl = "/" + this.pageUrl;
            }
        }
    }

    // Validation method that returns list of errors
    public List<String> validate() {
        List<String> errors = new ArrayList<>();
        
        if (userId == null || userId.isBlank()) {
            errors.add("userId is required");
        } else if (userId.length() > 100) {
            errors.add("userId must not exceed 100 characters");
        }
        
        if (eventType == null || eventType.isBlank()) {
            errors.add("eventType is required");
        } else if (!eventType.matches("^(page_view|click|form_submit|custom)$")) {
            errors.add("eventType must be one of: page_view, click, form_submit, custom");
        }
        
        if (pageUrl == null || pageUrl.isBlank()) {
            errors.add("pageUrl is required");
        } else if (pageUrl.length() > 500) {
            errors.add("pageUrl must not exceed 500 characters");
        } else if (!pageUrl.matches("^/[a-zA-Z0-9-_~\\\\./]*$")) {
            errors.add("pageUrl must be a valid path starting with /");
        }
        
        if (timestamp == null) {
            errors.add("timestamp is required");
        } else if (timestamp.isAfter(LocalDateTime.now())) {
            errors.add("timestamp cannot be in the future");
        }
        
        return errors;
    }

    // Convenience method for quick validation check
    public boolean isValid() {
        return validate().isEmpty();
    }

    @Override
    public String toString() {
        return "UserEvent{" +
                "userId='" + userId + '\'' +
                ", eventType='" + eventType + '\'' +
                ", pageUrl='" + pageUrl + '\'' +
                ", timestamp=" + timestamp +
                '}';
    }
}