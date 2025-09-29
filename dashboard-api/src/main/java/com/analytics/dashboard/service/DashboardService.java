package com.analytics.dashboard.service;

import com.analytics.dashboard.entity.PageViewAggregation;
import com.analytics.dashboard.repository.PageViewAggregationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DashboardService {
    
    @Autowired
    private PageViewAggregationRepository repository;
    
    // Get page view trends for the last N hours
    public List<PageViewAggregation> getPageViewTrends(int hoursBack) {
        LocalDateTime end = LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES);
        LocalDateTime start = end.minusHours(hoursBack);
        return repository.findByTimeWindowBetweenOrderByViewCountDesc(start, end);
    }
    
    // Get most popular pages for the last N hours
    public List<Object[]> getPopularPages(int hoursBack) {
        LocalDateTime end = LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES);
        LocalDateTime start = end.minusHours(hoursBack);
        return repository.findPopularPagesByTimeWindow(start, end);
    }
    
    // Get real-time data for the current minute
    public List<PageViewAggregation> getRealTimeData() {
        LocalDateTime currentMinute = LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES);
        return repository.findByTimeWindow(currentMinute);
    }
    
    // Get user activity metrics (total views for period)
    public Long getUserActivity(int hoursBack) {
        LocalDateTime end = LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES);
        LocalDateTime start = end.minusHours(hoursBack);
        
        List<PageViewAggregation> aggregations = repository.findByTimeWindowBetweenOrderByViewCountDesc(start, end);
        return aggregations.stream()
                .mapToLong(PageViewAggregation::getViewCount)
                .sum();
    }
}
