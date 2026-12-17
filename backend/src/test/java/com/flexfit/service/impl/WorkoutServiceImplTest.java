package com.flexfit.service.impl;

import com.flexfit.dto.*;
import com.flexfit.entity.MemberWorkout;
import com.flexfit.entity.User;
import com.flexfit.entity.WorkoutPlan;
import com.flexfit.enums.DifficultyLevel;
import com.flexfit.enums.Role;
import com.flexfit.exception.UnauthorizedAccessException;
import com.flexfit.repository.ExerciseRepository;
import com.flexfit.repository.MemberWorkoutRepository;
import com.flexfit.repository.UserRepository;
import com.flexfit.repository.WorkoutPlanRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WorkoutServiceImplTest {

    @Mock private WorkoutPlanRepository workoutPlanRepository;
    @Mock private ExerciseRepository exerciseRepository;
    @Mock private MemberWorkoutRepository memberWorkoutRepository;
    @Mock private UserRepository userRepository;

    @InjectMocks
    private WorkoutServiceImpl workoutService;

    @Test
    void createWorkoutPlan_validTrainer_returnsPlan() {
        User trainer = User.builder().id(10L).fullName("Trainer").email("t@flexfit.com").role(Role.TRAINER).build();
        WorkoutPlanRequest req = WorkoutPlanRequest.builder()
                .title("Hypertrophy")
                .difficulty(DifficultyLevel.INTERMEDIATE)
                .duration(45)
                .build();
        WorkoutPlan saved = WorkoutPlan.builder().id(1L).title("Hypertrophy").difficulty(DifficultyLevel.INTERMEDIATE)
                .duration(45).trainer(trainer).build();

        when(userRepository.findByEmail("t@flexfit.com")).thenReturn(Optional.of(trainer));
        when(workoutPlanRepository.save(any(WorkoutPlan.class))).thenReturn(saved);

        WorkoutPlanResponse res = workoutService.createWorkoutPlan("t@flexfit.com", req);
        assertEquals("Hypertrophy", res.getTitle());
        assertEquals(10L, res.getTrainerId());
    }

    @Test
    void updateWorkoutPlan_nonOwnerTrainer_throwsUnauthorizedAccess() {
        User owner = User.builder().id(10L).role(Role.TRAINER).build();
        User otherTrainer = User.builder().id(20L).email("other@flexfit.com").role(Role.TRAINER).build();
        WorkoutPlan plan = WorkoutPlan.builder().id(1L).trainer(owner).build();

        when(userRepository.findByEmail("other@flexfit.com")).thenReturn(Optional.of(otherTrainer));
        when(workoutPlanRepository.findById(1L)).thenReturn(Optional.of(plan));

        assertThrows(UnauthorizedAccessException.class,
                () -> workoutService.updateWorkoutPlan("other@flexfit.com", 1L, new WorkoutPlanRequest()));
    }

    @Test
    void assignWorkout_validRequest_returnsMemberWorkout() {
        User trainer = User.builder().id(10L).email("t@flexfit.com").role(Role.TRAINER).build();
        User member = User.builder().id(30L).fullName("Member").role(Role.MEMBER).build();
        WorkoutPlan plan = WorkoutPlan.builder().id(1L).title("HIIT").difficulty(DifficultyLevel.BEGINNER)
                .duration(30).trainer(trainer).build();
        MemberWorkout saved = MemberWorkout.builder().id(5L).member(member).workoutPlan(plan).completionPercentage(0).build();

        when(userRepository.findByEmail("t@flexfit.com")).thenReturn(Optional.of(trainer));
        when(workoutPlanRepository.findById(1L)).thenReturn(Optional.of(plan));
        when(userRepository.findById(30L)).thenReturn(Optional.of(member));
        when(memberWorkoutRepository.save(any(MemberWorkout.class))).thenReturn(saved);

        MemberWorkoutResponse res = workoutService.assignWorkout("t@flexfit.com", new AssignWorkoutRequest(30L, 1L, null));
        assertEquals(30L, res.getMemberId());
        assertEquals("HIIT", res.getWorkoutPlanTitle());
    }
}
