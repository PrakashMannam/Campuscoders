package com.campuscoders.backend.dailychallenge;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import com.campuscoders.backend.dailychallenge.dto.CreateDailyChallengeRequest;
import com.campuscoders.backend.dailychallenge.dto.UpdateDailyChallengeRequest;
import com.campuscoders.backend.dailychallenge.repository.CodingProblemRepository;
import com.campuscoders.backend.dailychallenge.repository.DailyChallengeRepository;
import com.campuscoders.backend.exception.CustomException;
import com.campuscoders.backend.learningpath.DifficultyLevel;

@ExtendWith(MockitoExtension.class)
class DailyChallengeServiceTest {

  @Mock
  private CodingProblemRepository codingProblemRepository;

  @Mock
  private DailyChallengeRepository dailyChallengeRepository;

  @InjectMocks
  private DailyChallengeService dailyChallengeService;

  @Test
  void createDailyChallenge_inactiveProblem_throwsBadRequest() {
    CodingProblem problem = problem(1L, false);
    when(codingProblemRepository.findById(1L)).thenReturn(Optional.of(problem));

    CustomException ex = assertThrows(CustomException.class, () ->
        dailyChallengeService.createDailyChallenge(new CreateDailyChallengeRequest(1L, LocalDate.of(2026, 12, 23))));

    assertEquals(HttpStatus.BAD_REQUEST, ex.getHttpStatus());
    verify(dailyChallengeRepository, never()).save(any());
  }

  @Test
  void updateDailyChallenge_duplicateActiveDate_throwsConflict() {
    LocalDate date = LocalDate.of(2026, 12, 23);
    CodingProblem problem = problem(2L, true);
    DailyChallenge existing = new DailyChallenge();
    existing.setId(10L);
    existing.setCodingProblem(problem);
    existing.setChallengeDate(date.minusDays(1));
    existing.setActive(true);

    when(dailyChallengeRepository.findById(10L)).thenReturn(Optional.of(existing));
    when(codingProblemRepository.findById(2L)).thenReturn(Optional.of(problem));
    when(dailyChallengeRepository.existsByChallengeDateAndActiveTrueAndIdNot(date, 10L)).thenReturn(true);

    CustomException ex = assertThrows(CustomException.class, () ->
        dailyChallengeService.updateDailyChallenge(10L, new UpdateDailyChallengeRequest(2L, date, true)));

    assertEquals(HttpStatus.CONFLICT, ex.getHttpStatus());
    verify(dailyChallengeRepository, never()).save(any());
  }

  @Test
  void activateDailyChallenge_duplicateActiveDate_throwsConflict() {
    LocalDate date = LocalDate.of(2026, 12, 23);
    CodingProblem problem = problem(2L, true);
    DailyChallenge existing = new DailyChallenge();
    existing.setId(11L);
    existing.setCodingProblem(problem);
    existing.setChallengeDate(date);
    existing.setActive(false);

    when(dailyChallengeRepository.findById(11L)).thenReturn(Optional.of(existing));
    when(dailyChallengeRepository.existsByChallengeDateAndActiveTrueAndIdNot(date, 11L)).thenReturn(true);

    CustomException ex = assertThrows(CustomException.class, () ->
        dailyChallengeService.activateDailyChallenge(11L));

    assertEquals(HttpStatus.CONFLICT, ex.getHttpStatus());
    verify(dailyChallengeRepository, never()).save(any());
  }

  @Test
  void activateDailyChallenge_inactiveProblem_throwsBadRequest() {
    LocalDate date = LocalDate.of(2026, 12, 23);
    CodingProblem problem = problem(3L, false);
    DailyChallenge existing = new DailyChallenge();
    existing.setId(12L);
    existing.setCodingProblem(problem);
    existing.setChallengeDate(date);
    existing.setActive(false);

    when(dailyChallengeRepository.findById(12L)).thenReturn(Optional.of(existing));

    CustomException ex = assertThrows(CustomException.class, () ->
        dailyChallengeService.activateDailyChallenge(12L));

    assertEquals(HttpStatus.BAD_REQUEST, ex.getHttpStatus());
    verify(dailyChallengeRepository, never()).save(any());
  }

  private static CodingProblem problem(Long id, boolean active) {
    CodingProblem p = new CodingProblem();
    p.setId(id);
    p.setTitle("Two Sum");
    p.setPlatform("LeetCode");
    p.setProblemUrl("https://leetcode.com/problems/two-sum/");
    p.setDifficulty(DifficultyLevel.BEGINNER);
    p.setActive(active);
    return p;
  }
}
