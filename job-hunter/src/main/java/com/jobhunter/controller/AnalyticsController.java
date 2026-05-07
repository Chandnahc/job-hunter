package com.jobhunter.controller;

import com.jobhunter.dto.AnalyticsDashboardResponse;
import com.jobhunter.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    /**
     * Recruiter dashboard — hiring trends, application funnel, top skills.
     */
    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('RECRUITER')")
    public ResponseEntity<AnalyticsDashboardResponse> getDashboard() {
        return ResponseEntity.ok(analyticsService.getRecruiterDashboard());
    }
}
