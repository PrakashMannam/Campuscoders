package com.campuscoders.backend.learningpath.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.campuscoders.backend.learningpath.LearningResource;

public interface LearningResourceRepository extends JpaRepository<LearningResource, Long> {

  // Fetches visible resources for general browsing pages.
  List<LearningResource> findByActiveTrueOrderByTitleAsc();

  Page<LearningResource> findByActiveTrue(Pageable pageable);

  long countByActiveTrue();

  // Fetches one visible resource for public detail views.
  Optional<LearningResource> findByIdAndActiveTrue(Long id);

  List<LearningResource> findByIdInAndActiveTrue(Collection<Long> ids);

  // Fetches visible resources in the exact order the topic detail page should show them.
  List<LearningResource> findByTopicIdAndActiveTrueOrderBySortOrderAsc(Long topicId);

  List<LearningResource> findByTopicIdInAndActiveTrueOrderBySortOrderAsc(Collection<Long> topicIds);

  @EntityGraph(attributePaths = {"topic", "topic.learningPath"})
  @Query("SELECT r FROM LearningResource r")
  List<LearningResource> findAllWithTopicAndPath();

  @Query("SELECT t.learningPath.id, COUNT(r) FROM LearningResource r JOIN r.topic t "
      + "WHERE r.active = true AND t.active = true AND t.learningPath.id IN :pathIds "
      + "GROUP BY t.learningPath.id")
  List<Object[]> countActiveByLearningPathIds(@Param("pathIds") Collection<Long> pathIds);

  List<LearningResource> findByTopicId(Long topicId);

  Optional<LearningResource> findByTopicIdAndUrl(Long topicId, String url);

  // Count active resources belonging to a specific Learning Path for percentage calculations.
  long countByTopicLearningPathIdAndActiveTrue(Long learningPathId);

  // Count active resources belonging to a specific Topic for percentage calculations.
  long countByTopicIdAndActiveTrue(Long topicId);
}