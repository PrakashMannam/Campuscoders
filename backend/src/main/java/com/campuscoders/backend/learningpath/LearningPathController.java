package com.campuscoders.backend.learningpath;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.campuscoders.backend.common.dto.PageResponse;
import com.campuscoders.backend.learningpath.dto.CreateLearningPathRequest;
import com.campuscoders.backend.learningpath.dto.LearningPathDetailsResponse;
import com.campuscoders.backend.learningpath.dto.LearningPathResponse;
import com.campuscoders.backend.learningpath.dto.TopicResponse;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/learning-paths")
@Tag(name = "Learning Paths", description = "Browse learning paths and toggle bookmarks")
public class LearningPathController {

  private final LearningPathService learningPathService;
  private final TopicService topicService;

  public LearningPathController(
      LearningPathService learningPathService,
      TopicService topicService) {
    this.learningPathService = learningPathService;
    this.topicService = topicService;
  }

  // Admin-facing endpoint for creating a new learning path.
  @PreAuthorize("hasRole('ADMIN')")
  @PostMapping
  public LearningPathResponse createLearningPath(
      @Valid @RequestBody CreateLearningPathRequest request) {
    return learningPathService.createLearningPath(request);
  }

  // Public/student endpoint used by the frontend Learning Hub / Placement pages.
  @GetMapping
  public PageResponse<LearningPathResponse> getAllLearningPaths(
      @RequestParam(required = false) String category,
      @PageableDefault(page = 0, size = 10, sort = "title", direction = Sort.Direction.ASC) Pageable pageable) {
    return learningPathService.getAllActiveLearningPaths(category, pageable);
  }

  // Page-friendly endpoint for one learning path with its topics and resources.
  @GetMapping("/{slug}/details")
  public LearningPathDetailsResponse getLearningPathDetailsBySlug(@PathVariable String slug) {
    return learningPathService.getLearningPathDetailsBySlug(slug);
  }

  // Fetches one path by its URL-friendly slug, for pages like /resources/java-full-stack.
  @GetMapping("/{slug}")
  public LearningPathResponse getLearningPathBySlug(@PathVariable String slug) {
    return learningPathService.getLearningPathBySlug(slug);
  }

  // Fetches topics belonging to one learning path, sorted by sortOrder.
  @GetMapping("/{slug}/topics")
  public List<TopicResponse> getTopicsByLearningPathSlug(@PathVariable String slug) {
    return topicService.getActiveTopicsByLearningPathSlug(slug);
  }

  // Toggles the bookmark status of a learning path for the authenticated user.
  @PostMapping("/{id}/bookmark")
  public com.campuscoders.backend.common.dto.BookmarkToggleResponse toggleBookmark(
      org.springframework.security.core.Authentication authentication,
      @PathVariable Long id) {
    return learningPathService.toggleBookmark(authentication.getName(), id);
  }
}