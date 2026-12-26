package com.campuscoders.backend.dashboard;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.campuscoders.backend.dashboard.dto.DashboardSummaryResponse;
import com.campuscoders.backend.security.CustomUserDetails;

import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/dashboard")
@Tag(name = "Dashboard", description = "Student dashboard summary")
public class DashboardController {

  private final DashboardService dashboardService;

  public DashboardController(DashboardService dashboardService) {
    this.dashboardService = dashboardService;
  }

  @GetMapping("/summary")
  public DashboardSummaryResponse getDashboardSummary(Authentication authentication) {
    if (authentication.getPrincipal() instanceof CustomUserDetails userDetails) {
      return dashboardService.getDashboardSummary(userDetails.getUser());
    }
    return dashboardService.getDashboardSummary(authentication.getName());
  }
}