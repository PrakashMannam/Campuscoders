package com.campuscoders.backend.discussion.repository;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.campuscoders.backend.discussion.DiscussionReply;

public interface DiscussionReplyRepository extends JpaRepository<DiscussionReply, Long> {

  @EntityGraph(attributePaths = "author")
  List<DiscussionReply> findByPostIdAndActiveTrueOrderByCreatedAtAsc(Long postId);

  List<DiscussionReply> findByPostIdOrderByCreatedAtAsc(Long postId);

  long countByPostIdAndActiveTrue(Long postId);

  @Query("SELECT r.post.id, COUNT(r) FROM DiscussionReply r WHERE r.active = true AND r.post.id IN :postIds GROUP BY r.post.id")
  List<Object[]> countActiveByPostIds(@Param("postIds") Collection<Long> postIds);

  @Query("SELECT r.author.id, r.author.fullName, r.author.avatarUrl, COUNT(r) as repliesCount FROM DiscussionReply r WHERE r.active = true GROUP BY r.author.id, r.author.fullName, r.author.avatarUrl ORDER BY repliesCount DESC")
  List<Object[]> findTopContributors(org.springframework.data.domain.Pageable pageable);
}
