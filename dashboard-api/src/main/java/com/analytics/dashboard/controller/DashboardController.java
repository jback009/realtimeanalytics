package com.analytics.dashboard.controller;

import com.analytics.dashboard.entity.PageViewAggregation;
import com.analytics.dashboard.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/metrics")
@CrossOrigin(origins = "*")
public class DashboardController {
    
    @Autowired
    private DashboardService dashboardService;
    
    @GetMapping("/page-views")
    public ResponseEntity<List<PageViewAggregation>> getPageViewTrends(
            @RequestParam(defaultValue = "1") int hoursBack) {
        return ResponseEntity.ok(dashboardService.getPageViewTrends(hoursBack));
    }
    
    @GetMapping("/popular-pages")
    public ResponseEntity<List<Object[]>> getPopularPages(
            @RequestParam(defaultValue = "24") int hoursBack) {
        return ResponseEntity.ok(dashboardService.getPopularPages(hoursBack));
    }
    
    @GetMapping("/user-activity")
    public ResponseEntity<Map<String, Long>> getUserActivity(
            @RequestParam(defaultValue = "1") int hoursBack) {
        Long totalViews = dashboardService.getUserActivity(hoursBack);
        Map<String, Long> response = new HashMap<>();
        response.put("totalViews", totalViews);
        response.put("timePeriodHours", (long) hoursBack);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/realtime")
    public ResponseEntity<List<PageViewAggregation>> getRealTimeData() {
        return ResponseEntity.ok(dashboardService.getRealTimeData());
    }
    
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> healthCheck() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "Dashboard API");
        response.put("timestamp", java.time.LocalDateTime.now().toString());
        return ResponseEntity.ok(response);
    }
}
