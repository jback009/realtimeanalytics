package com.analytics.dashboard.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "page_view_aggregations")
public class PageViewAggregation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "page_url", nullable = false)
    private String pageUrl;
    
    @Column(name = "time_window", nullable = false)
    private LocalDateTime timeWindow;
    
    @Column(name = "view_count", nullable = false)
    private Long viewCount;
    
    @Column(name = "last_updated")
    private LocalDateTime lastUpdated;
    
    // Constructors
    public PageViewAggregation() {}
    
    public PageViewAggregation(String pageUrl, LocalDateTime timeWindow, Long viewCount) {
        this.pageUrl = pageUrl;
        this.timeWindow = timeWindow;
        this.viewCount = viewCount;
        this.lastUpdated = LocalDateTime.now();
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getPageUrl() { return pageUrl; }
    public void setPageUrl(String pageUrl) { this.pageUrl = pageUrl; }
    
    public LocalDateTime getTimeWindow() { return timeWindow; }
    public void setTimeWindow(LocalDateTime timeWindow) { this.timeWindow = timeWindow; }
    
    public Long getViewCount() { return viewCount; }
    public void setViewCount(Long viewCount) { 
        this.viewCount = viewCount; 
        this.lastUpdated = LocalDateTime.now();
    }
    
    public LocalDateTime getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(LocalDateTime lastUpdated) { this.lastUpdated = lastUpdated; }
}
