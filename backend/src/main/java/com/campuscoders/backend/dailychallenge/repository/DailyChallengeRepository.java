package com.campuscoders.backend.dailychallenge.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.campuscoders.backend.dailychallenge.DailyChallenge;

public interface DailyChallengeRepository extends JpaRepository<DailyChallenge, Long> {

  // Finds active daily challenge mapped to the target date.
  @EntityGraph(attributePaths = "codingProblem")
  Optional<DailyChallenge> findByChallengeDateAndActiveTrue(LocalDate challengeDate);

  Optional<DailyChallenge> findByChallengeDate(LocalDate challengeDate);

  boolean existsByChallengeDateAndActiveTrue(LocalDate challengeDate);

  boolean existsByChallengeDateAndActiveTrueAndIdNot(LocalDate challengeDate, Long id);

  @EntityGraph(attributePaths = "codingProblem")
  List<DailyChallenge> findByActiveTrueOrderByChallengeDateDesc();

  @EntityGraph(attributePaths = "codingProblem")
  List<DailyChallenge> findAllByOrderByChallengeDateDesc();
}
