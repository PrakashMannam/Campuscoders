package com.campuscoders.backend.dailychallenge;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.campuscoders.backend.dailychallenge.dto.DailyChallengeResponse;

import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/daily-challenge")
@Tag(name = "Daily Challenge", description = "Today's coding challenge and history")
public class DailyChallengeController {

  private final DailyChallengeService dailyChallengeService;

  public DailyChallengeController(DailyChallengeService dailyChallengeService) {
    this.dailyChallengeService = dailyChallengeService;
  }

  // Returns today's active Problem of the Day (curated external link).
  @GetMapping("/today")
  public DailyChallengeResponse getTodayChallenge(Authentication authentication) {
    return dailyChallengeService.getTodayChallenge(authentication.getName());
  }

  // Returns past daily challenges for historical overview.
  @GetMapping("/history")
  public List<DailyChallengeResponse> getChallengeHistory(Authentication authentication) {
    return dailyChallengeService.getChallengeHistory(authentication.getName());
  }
}
