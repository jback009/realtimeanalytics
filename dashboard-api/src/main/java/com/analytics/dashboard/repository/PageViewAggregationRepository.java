package com.analytics.dashboard.repository;

import com.analytics.dashboard.entity.PageViewAggregation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface PageViewAggregationRepository extends JpaRepository<PageViewAggregation, Long> {
    
    // Find aggregations for a specific time window
    List<PageViewAggregation> findByTimeWindow(LocalDateTime timeWindow);
    
    // Find aggregations for a specific page URL within a time range
    List<PageViewAggregation> findByPageUrlAndTimeWindowBetween(
        String pageUrl, LocalDateTime start, LocalDateTime end);
    
    // Get aggregations within a time range, ordered by view count descending
    List<PageViewAggregation> findByTimeWindowBetweenOrderByViewCountDesc(
        LocalDateTime start, LocalDateTime end);
    
    // Get total views for a page within a time range
    @Query("SELECT SUM(p.viewCount) FROM PageViewAggregation p WHERE p.pageUrl = :pageUrl AND p.timeWindow BETWEEN :start AND :end")
    Long sumViewCountByPageUrlAndTimeWindowBetween(
        @Param("pageUrl") String pageUrl, 
        @Param("start") LocalDateTime start, 
        @Param("end") LocalDateTime end);
    
    // Get most popular pages within a time range
    @Query("SELECT p.pageUrl, SUM(p.viewCount) as totalViews " +
           "FROM PageViewAggregation p " +
           "WHERE p.timeWindow BETWEEN :start AND :end " +
           "GROUP BY p.pageUrl " +
           "ORDER BY totalViews DESC")
    List<Object[]> findPopularPagesByTimeWindow(
        @Param("start") LocalDateTime start, 
        @Param("end") LocalDateTime end);
}
