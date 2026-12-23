package com.campuscoders.backend.learningpath.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.campuscoders.backend.learningpath.Topic;

public interface TopicRepository extends JpaRepository<Topic, Long> {

  @EntityGraph(attributePaths = "learningPath")
  @Query("SELECT t FROM Topic t")
  List<Topic> findAllWithLearningPath();

  // Fetches visible topics in the exact order the frontend should display them.
  List<Topic> findByLearningPathIdAndActiveTrueOrderBySortOrderAsc(Long learningPathId);

  List<Topic> findByLearningPathId(Long learningPathId);

  Optional<Topic> findBySlug(String slug);

  Optional<Topic> findBySlugAndActiveTrue(String slug);

  boolean existsBySlug(String slug);
}