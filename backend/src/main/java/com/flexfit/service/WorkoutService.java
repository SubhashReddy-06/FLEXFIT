package com.flexfit.service;

import com.flexfit.dto.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface WorkoutService {
    WorkoutPlanResponse createWorkoutPlan(String trainerEmail, WorkoutPlanRequest request);
    WorkoutPlanResponse updateWorkoutPlan(String trainerEmail, Long planId, WorkoutPlanRequest request);
    void deleteWorkoutPlan(String trainerEmail, Long planId);
    Page<WorkoutPlanResponse> getWorkoutPlans(Pageable pageable);
    WorkoutPlanResponse getWorkoutPlanById(Long planId);
    ExerciseResponse addExercise(String trainerEmail, Long planId, ExerciseRequest request);
    List<ExerciseResponse> getExercisesByPlan(Long planId);
    MemberWorkoutResponse assignWorkout(String trainerEmail, AssignWorkoutRequest request);
    List<MemberWorkoutResponse> getMyWorkouts(String memberEmail);
    MemberWorkoutResponse updateWorkoutProgress(String memberEmail, Long memberWorkoutId, UpdateWorkoutProgressRequest request);
}
