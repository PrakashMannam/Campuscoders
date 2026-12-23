package com.campuscoders.backend.learningpath;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.campuscoders.backend.learningpath.dto.CreateTopicRequest;
import com.campuscoders.backend.learningpath.dto.LearningResourceResponse;
import com.campuscoders.backend.learningpath.dto.TopicResponse;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/topics")
@Tag(name = "Topics", description = "Browse learning topics and toggle bookmarks")
public class TopicController {

  private final TopicService topicService;
  private final LearningResourceService learningResourceService;

  public TopicController(
      TopicService topicService,
      LearningResourceService learningResourceService) {
    this.topicService = topicService;
    this.learningResourceService = learningResourceService;
  }

  // Admin-facing endpoint for creating a topic under an existing learning path.
  @PreAuthorize("hasRole('ADMIN')")
  @PostMapping
  public TopicResponse createTopic(@Valid @RequestBody CreateTopicRequest request) {
    return topicService.createTopic(request);
  }

  // Fetches resources belonging to one topic, sorted by sortOrder.
  @GetMapping("/{slug}")
  public TopicResponse getActiveTopicBySlug(@PathVariable String slug) {
    return topicService.getActiveTopicBySlug(slug);
  }

  @GetMapping("/{slug}/resources")
  public List<LearningResourceResponse> getResourcesByTopicSlug(@PathVariable String slug) {
    return learningResourceService.getActiveResourcesByTopicSlug(slug);
  }

  // Toggles the bookmark status of a topic for the authenticated user.
  @PostMapping("/{id}/bookmark")
  public com.campuscoders.backend.common.dto.BookmarkToggleResponse toggleBookmark(
      org.springframework.security.core.Authentication authentication,
      @PathVariable Long id) {
    return topicService.toggleBookmark(authentication.getName(), id);
  }
}