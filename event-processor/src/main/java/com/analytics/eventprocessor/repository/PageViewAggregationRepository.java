package com.analytics.eventprocessor.repository;

import com.analytics.eventprocessor.entity.PageViewAggregation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface PageViewAggregationRepository extends JpaRepository<PageViewAggregation, Long> {
    
    // Find aggregation for a specific time window and page URL
    Optional<PageViewAggregation> findByTimeWindowAndPageUrl(LocalDateTime timeWindow, String pageUrl);
    
    // Custom query to increment view count atomically
    @Modifying
    @Query("UPDATE PageViewAggregation p SET p.viewCount = p.viewCount + 1, p.lastUpdated = :now WHERE p.timeWindow = :timeWindow AND p.pageUrl = :pageUrl")
    int incrementViewCount(@Param("timeWindow") LocalDateTime timeWindow, 
                            @Param("pageUrl") String pageUrl, 
                            @Param("now") LocalDateTime now); 
}