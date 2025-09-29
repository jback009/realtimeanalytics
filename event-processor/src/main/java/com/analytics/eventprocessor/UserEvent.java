package com.analytics.eventprocessor;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;

public class UserEvent {
    private String userId;
    private String eventType;
    private String pageUrl;
    private LocalDateTime timestamp;

    // Default constructor
    public UserEvent() {}

    // Parameterized constructor
    public UserEvent(@JsonProperty("userId") String userId,
                    @JsonProperty("eventType") String eventType,
                    @JsonProperty("pageUrl") String pageUrl,
                    @JsonProperty("timestamp") LocalDateTime timestamp) {
        this.userId = userId;
        this.eventType = eventType;
        this.pageUrl = pageUrl;
        this.timestamp = timestamp;
    }

    // Getters and setters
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