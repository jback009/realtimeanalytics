package com.analytics.eventprocessor.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "page_view_aggregations")
public class PageViewAggregation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "time_window", nullable = false)
    private LocalDateTime timeWindow; // Start of the minute window

    @Column(name = "page_url", nullable = false)
    private String pageUrl;

    @Column(name = "view_count", nullable = false)
    private Long viewCount;

    @Column(name = "last_updated")
    private LocalDateTime lastUpdated;

    // Default constructor
    public PageViewAggregation() {}

    public PageViewAggregation(LocalDateTime timeWindow, String pageUrl, Long viewCount) {
        this.timeWindow = timeWindow;
        this.pageUrl = pageUrl;
        this.viewCount = viewCount;
        this.lastUpdated = LocalDateTime.now();
    }

    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public LocalDateTime getTimeWindow() { return timeWindow; }
    public void setTimeWindow(LocalDateTime timeWindow) { this.timeWindow = timeWindow; }

    public String getPageUrl() { return pageUrl; }
    public void setPageUrl(String pageUrl) { this.pageUrl = pageUrl; }

    public Long getViewCount() { return viewCount; }
    public void setViewCount(Long viewCount) { this.viewCount = viewCount; }

    public LocalDateTime getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(LocalDateTime lastUpdated) { this.lastUpdated = lastUpdated; }
}