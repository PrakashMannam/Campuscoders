package com.campuscoders.backend.learningpath;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.campuscoders.backend.bookmark.UserBookmarkedTopic;
import com.campuscoders.backend.bookmark.repository.UserBookmarkedResourceRepository;
import com.campuscoders.backend.bookmark.repository.UserBookmarkedTopicRepository;
import com.campuscoders.backend.common.dto.BookmarkToggleResponse;
import com.campuscoders.backend.learningpath.dto.CreateTopicRequest;
import com.campuscoders.backend.learningpath.dto.TopicResponse;
import com.campuscoders.backend.learningpath.dto.UpdateTopicRequest;
import com.campuscoders.backend.learningpath.repository.LearningPathRepository;
import com.campuscoders.backend.learningpath.repository.TopicRepository;
import com.campuscoders.backend.learningprogress.repository.UserLearningResourceRepository;
import com.campuscoders.backend.user.User;
import com.campuscoders.backend.user.repository.UserRepository;

@Service
public class TopicService {

  private final TopicRepository topicRepository;
  private final LearningPathRepository learningPathRepository;
  private final UserBookmarkedTopicRepository userBookmarkedTopicRepository;
  private final UserBookmarkedResourceRepository userBookmarkedResourceRepository;
  private final UserLearningResourceRepository userLearningResourceRepository;
  private final UserRepository userRepository;

  public TopicService(
      TopicRepository topicRepository,
      LearningPathRepository learningPathRepository,
      UserBookmarkedTopicRepository userBookmarkedTopicRepository,
      UserBookmarkedResourceRepository userBookmarkedResourceRepository,
      UserLearningResourceRepository userLearningResourceRepository,
      UserRepository userRepository) {
    this.topicRepository = topicRepository;
    this.learningPathRepository = learningPathRepository;
    this.userBookmarkedTopicRepository = userBookmarkedTopicRepository;
    this.userBookmarkedResourceRepository = userBookmarkedResourceRepository;
    this.userLearningResourceRepository = userLearningResourceRepository;
    this.userRepository = userRepository;
  }

  @Transactional
  public BookmarkToggleResponse toggleBookmark(String userEmail, Long topicId) {
    User user = userRepository.findByEmail(userEmail)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    Topic topic = findTopicById(topicId);

    Optional<UserBookmarkedTopic> existingBookmark = userBookmarkedTopicRepository.findByUserIdAndTopicId(user.getId(),
        topic.getId());

    if (existingBookmark.isPresent()) {
      userBookmarkedTopicRepository.delete(existingBookmark.get());
      return new BookmarkToggleResponse(false);
    } else {
      if (!Boolean.TRUE.equals(topic.getActive())
          || !Boolean.TRUE.equals(topic.getLearningPath().getActive())) {
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Topic not found");
      }
      UserBookmarkedTopic newBookmark = new UserBookmarkedTopic();
      newBookmark.setUser(user);
      newBookmark.setTopic(topic);
      userBookmarkedTopicRepository.save(newBookmark);
      return new BookmarkToggleResponse(true);
    }
  }

  @Transactional
  public TopicResponse createTopic(CreateTopicRequest request) {
    // 1️⃣ Validate slug uniqueness to ensure clean, readable topic URLs.
    if (topicRepository.existsBySlug(request.slug())) {
      throw new ResponseStatusException(
          HttpStatus.CONFLICT,
          "Topic slug already exists");
    }

    // 2️⃣ Verify parent learning path exists before associating topic.
    LearningPath learningPath = findLearningPathById(request.learningPathId());

    // 3️⃣ Map DTO fields to entity and set active state to true.
    Topic topic = new Topic();
    topic.setLearningPath(learningPath);
    topic.setTitle(request.title());
    topic.setSlug(request.slug());
    topic.setDescription(request.description());
    topic.setEstimatedMinutes(request.estimatedMinutes());
    topic.setSortOrder(request.sortOrder());
    topic.setActive(true);

    Topic savedTopic = topicRepository.save(topic);

    return toResponse(savedTopic);
  }

  @Transactional
  public void deleteTopic(Long topicId) {
    Topic topic = findTopicById(topicId);

    // Clear dependent rows that are not cascade-owned by Topic (bookmarks + completions).
    userLearningResourceRepository.deleteByResourceTopicId(topicId);
    userBookmarkedResourceRepository.deleteByResourceTopicId(topicId);
    userBookmarkedTopicRepository.deleteByTopicId(topicId);

    // CascadeType.ALL + orphanRemoval removes LearningResource children.
    topicRepository.delete(topic);
  }

  @Transactional(readOnly = true)
  public TopicResponse getActiveTopicBySlug(String slug) {
    Topic topic = topicRepository.findBySlugAndActiveTrue(slug)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Topic not found"));
    if (!Boolean.TRUE.equals(topic.getLearningPath().getActive())) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Topic not found");
    }
    return toResponse(topic);
  }

  @Transactional(readOnly = true)
  public List<TopicResponse> getActiveTopicsByLearningPathSlug(String learningPathSlug) {
    LearningPath learningPath = learningPathRepository.findBySlugAndActiveTrue(learningPathSlug)
        .orElseThrow(() -> new ResponseStatusException(
            HttpStatus.NOT_FOUND,
            "Learning path not found"));

    return topicRepository.findByLearningPathIdAndActiveTrueOrderBySortOrderAsc(learningPath.getId())
        .stream()
        .map(this::toResponse)
        .toList();
  }

  // Multi-attribute sorting: Sorts topics first by Learning Path title, then by
  // numerical sort order, then alphabetically.
  @Transactional(readOnly = true)
  public List<TopicResponse> getTopicsForAdmin(Long learningPathId, Boolean active) {
    return topicRepository.findAllWithLearningPath()
        .stream()
        .filter(topic -> learningPathId == null || topic.getLearningPath().getId().equals(learningPathId))
        .filter(topic -> active == null || topic.getActive().equals(active))
        .sorted(Comparator
            .comparing((Topic topic) -> topic.getLearningPath().getTitle(), String.CASE_INSENSITIVE_ORDER)
            .thenComparing(topic -> nullSafeSortOrder(topic.getSortOrder()))
            .thenComparing(Topic::getTitle, String.CASE_INSENSITIVE_ORDER))
        .map(this::toResponse)
        .toList();
  }

  @Transactional
  public TopicResponse updateTopic(Long topicId, UpdateTopicRequest request) {
    Topic topic = findTopicById(topicId);
    LearningPath learningPath = findLearningPathById(request.learningPathId());

    if (!topic.getSlug().equals(request.slug()) && topicRepository.existsBySlug(request.slug())) {
      throw new ResponseStatusException(
          HttpStatus.CONFLICT,
          "Topic slug already exists");
    }

    // Admins can change topic details or move a topic to a different parent
    // learning path.
    topic.setLearningPath(learningPath);
    topic.setTitle(request.title());
    topic.setSlug(request.slug());
    topic.setDescription(request.description());
    topic.setEstimatedMinutes(request.estimatedMinutes());
    topic.setSortOrder(request.sortOrder());
    topic.setActive(request.active());

    Topic savedTopic = topicRepository.save(topic);

    return toResponse(savedTopic);
  }

  @Transactional
  public TopicResponse deactivateTopic(Long topicId) {
    Topic topic = findTopicById(topicId);
    topic.setActive(false);

    Topic savedTopic = topicRepository.save(topic);

    return toResponse(savedTopic);
  }

  @Transactional
  public TopicResponse activateTopic(Long topicId) {
    Topic topic = findTopicById(topicId);
    topic.setActive(true);

    Topic savedTopic = topicRepository.save(topic);

    return toResponse(savedTopic);
  }

  private LearningPath findLearningPathById(Long learningPathId) {
    return learningPathRepository.findById(learningPathId)
        .orElseThrow(() -> new ResponseStatusException(
            HttpStatus.NOT_FOUND,
            "Learning path not found"));
  }

  private Topic findTopicById(Long topicId) {
    return topicRepository.findById(topicId)
        .orElseThrow(() -> new ResponseStatusException(
            HttpStatus.NOT_FOUND,
            "Topic not found"));
  }

  // Null-safe comparator helper: Places items without a sort order at the end of
  // the list instead of throwing NullPointerException.
  private Integer nullSafeSortOrder(Integer sortOrder) {
    return sortOrder == null ? Integer.MAX_VALUE : sortOrder;
  }

  private TopicResponse toResponse(Topic topic) {
    return new TopicResponse(
        topic.getId(),
        topic.getLearningPath().getId(),
        topic.getLearningPath().getSlug(),
        topic.getLearningPath().getTitle(),
        topic.getTitle(),
        topic.getSlug(),
        topic.getDescription(),
        topic.getEstimatedMinutes(),
        topic.getSortOrder(),
        topic.getActive());
  }
}