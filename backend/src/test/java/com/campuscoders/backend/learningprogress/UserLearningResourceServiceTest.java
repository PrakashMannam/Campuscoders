package com.campuscoders.backend.learningprogress;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.campuscoders.backend.exception.CustomException;
import com.campuscoders.backend.learningpath.LearningPath;
import com.campuscoders.backend.learningpath.LearningResource;
import com.campuscoders.backend.learningpath.repository.LearningPathRepository;
import com.campuscoders.backend.learningpath.repository.LearningResourceRepository;
import com.campuscoders.backend.learningpath.repository.TopicRepository;
import com.campuscoders.backend.learningprogress.dto.CompleteResourceRequest;
import com.campuscoders.backend.learningprogress.dto.CompletedResourceResponse;
import com.campuscoders.backend.learningprogress.dto.LearningPathProgressResponse;
import com.campuscoders.backend.learningprogress.repository.UserLearningResourceRepository;
import com.campuscoders.backend.user.User;
import com.campuscoders.backend.user.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class UserLearningResourceServiceTest {

  @Mock
  private UserLearningResourceRepository ulrRepo;

  @Mock
  private UserRepository userRepo;

  @Mock
  private LearningResourceRepository lrRepo;

  @Mock
  private LearningPathRepository learningPathRepository;

  @Mock
  private TopicRepository topicRepository;

  @InjectMocks
  private UserLearningResourceService service;

  @Test
  void complete_firstTime_shouldSaveCompletion() {
    User user = new User();
    user.setId(1L);
    user.setEmail("student@campus.com");

    LearningResource resource = new LearningResource();
    resource.setId(100L);
    resource.setTitle("Java OOP Video");

    CompleteResourceRequest req = new CompleteResourceRequest(100L);

    when(userRepo.findByEmail("student@campus.com")).thenReturn(Optional.of(user));
    when(userRepo.findById(1L)).thenReturn(Optional.of(user));
    when(lrRepo.findById(100L)).thenReturn(Optional.of(resource));
    when(ulrRepo.findByUserIdAndResourceId(1L, 100L)).thenReturn(Optional.empty());

    UserLearningResource savedUlr = new UserLearningResource();
    savedUlr.setId(500L);
    savedUlr.setUser(user);
    savedUlr.setResource(resource);

    when(ulrRepo.save(any(UserLearningResource.class))).thenReturn(savedUlr);

    CompletedResourceResponse response = service.complete("student@campus.com", req);

    assertNotNull(response);
    assertEquals(100L, response.resourceId());
    assertEquals("Java OOP Video", response.resourceTitle());
    verify(ulrRepo).save(any(UserLearningResource.class));
  }

  @Test
  void uncomplete_existingCompletion_shouldDelete() {
    User user = new User();
    user.setId(1L);
    user.setEmail("student@campus.com");

    UserLearningResource savedUlr = new UserLearningResource();
    savedUlr.setId(500L);

    when(userRepo.findByEmail("student@campus.com")).thenReturn(Optional.of(user));
    when(ulrRepo.findByUserIdAndResourceId(1L, 100L)).thenReturn(Optional.of(savedUlr));

    service.uncomplete("student@campus.com", 100L);

    verify(ulrRepo).delete(savedUlr);
    verify(ulrRepo, never()).save(any(UserLearningResource.class));
  }

  @Test
  void complete_inactiveResource_shouldThrowBadRequest() {
    User user = new User();
    user.setId(1L);
    user.setEmail("student@campus.com");

    LearningResource resource = new LearningResource();
    resource.setId(101L);
    resource.setActive(false);

    when(userRepo.findByEmail("student@campus.com")).thenReturn(Optional.of(user));
    when(lrRepo.findById(101L)).thenReturn(Optional.of(resource));

    assertThrows(CustomException.class, () -> service.complete("student@campus.com", new CompleteResourceRequest(101L)));
    verify(ulrRepo, never()).save(any(UserLearningResource.class));
  }

  @Test
  void getLearningPathProgress_countsOnlyActiveCompletedAndCapsAt100() {
    User user = new User();
    user.setId(1L);
    user.setEmail("student@campus.com");

    LearningPath path = new LearningPath();
    path.setId(10L);
    path.setTitle("Java Backend");

    when(userRepo.findByEmail("student@campus.com")).thenReturn(Optional.of(user));
    when(learningPathRepository.findById(10L)).thenReturn(Optional.of(path));
    when(lrRepo.countByTopicLearningPathIdAndActiveTrue(10L)).thenReturn(4L);
    when(ulrRepo.countByUserIdAndResourceTopicLearningPathIdAndResourceActiveTrueAndResourceTopicActiveTrue(1L, 10L))
        .thenReturn(4L);

    LearningPathProgressResponse res = service.getLearningPathProgress("student@campus.com", 10L);

    assertEquals(100.0, res.progressPercentage());
    assertEquals(4L, res.completedResources());
    assertEquals(4L, res.totalResources());
  }
}
