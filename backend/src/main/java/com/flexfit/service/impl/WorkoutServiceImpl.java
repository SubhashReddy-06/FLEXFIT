package com.flexfit.service.impl;

import com.flexfit.dto.*;
import com.flexfit.entity.Exercise;
import com.flexfit.entity.MemberWorkout;
import com.flexfit.entity.User;
import com.flexfit.entity.WorkoutPlan;
import com.flexfit.enums.Role;
import com.flexfit.enums.WorkoutStatus;
import com.flexfit.exception.ResourceNotFoundException;
import com.flexfit.exception.UnauthorizedAccessException;
import com.flexfit.repository.ExerciseRepository;
import com.flexfit.repository.MemberWorkoutRepository;
import com.flexfit.repository.UserRepository;
import com.flexfit.repository.WorkoutPlanRepository;
import com.flexfit.service.WorkoutService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class WorkoutServiceImpl implements WorkoutService {

    private final WorkoutPlanRepository workoutPlanRepository;
    private final ExerciseRepository exerciseRepository;
    private final MemberWorkoutRepository memberWorkoutRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public WorkoutPlanResponse createWorkoutPlan(String trainerEmail, WorkoutPlanRequest request) {
        User trainer = findUserByEmail(trainerEmail);
        WorkoutPlan plan = WorkoutPlan.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .difficulty(request.getDifficulty())
                .duration(request.getDuration())
                .trainer(trainer)
                .build();
        return toPlanResponse(workoutPlanRepository.save(plan));
    }

    @Override
    @Transactional
    public WorkoutPlanResponse updateWorkoutPlan(String trainerEmail, Long planId, WorkoutPlanRequest request) {
        User actor = findUserByEmail(trainerEmail);
        WorkoutPlan plan = findPlanById(planId);
        verifyPlanOwnership(actor, plan);

        plan.setTitle(request.getTitle());
        plan.setDescription(request.getDescription());
        plan.setDifficulty(request.getDifficulty());
        plan.setDuration(request.getDuration());
        return toPlanResponse(workoutPlanRepository.save(plan));
    }

    @Override
    @Transactional
    public void deleteWorkoutPlan(String trainerEmail, Long planId) {
        User actor = findUserByEmail(trainerEmail);
        WorkoutPlan plan = findPlanById(planId);
        verifyPlanOwnership(actor, plan);
        workoutPlanRepository.delete(plan);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<WorkoutPlanResponse> getWorkoutPlans(Pageable pageable) {
        return workoutPlanRepository.findAll(pageable).map(this::toPlanResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public WorkoutPlanResponse getWorkoutPlanById(Long planId) {
        return toPlanResponse(findPlanById(planId));
    }

    @Override
    @Transactional
    public ExerciseResponse addExercise(String trainerEmail, Long planId, ExerciseRequest request) {
        User actor = findUserByEmail(trainerEmail);
        WorkoutPlan plan = findPlanById(planId);
        verifyPlanOwnership(actor, plan);

        Exercise exercise = Exercise.builder()
                .name(request.getName())
                .description(request.getDescription())
                .muscleGroup(request.getMuscleGroup())
                .sets(request.getSets())
                .repetitions(request.getRepetitions())
                .duration(request.getDuration())
                .workoutPlan(plan)
                .build();
        return toExerciseResponse(exerciseRepository.save(exercise));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExerciseResponse> getExercisesByPlan(Long planId) {
        findPlanById(planId);
        return exerciseRepository.findByWorkoutPlanId(planId).stream()
                .map(this::toExerciseResponse)
                .toList();
    }

    @Override
    @Transactional
    public MemberWorkoutResponse assignWorkout(String trainerEmail, AssignWorkoutRequest request) {
        User actor = findUserByEmail(trainerEmail);
        WorkoutPlan plan = findPlanById(request.getWorkoutPlanId());
        verifyPlanOwnership(actor, plan);

        User member = userRepository.findById(request.getMemberId())
                .orElseThrow(() -> new ResourceNotFoundException("Member not found with id: " + request.getMemberId()));

        MemberWorkout assignment = MemberWorkout.builder()
                .member(member)
                .workoutPlan(plan)
                .assignedDate(request.getAssignedDate() != null ? request.getAssignedDate() : LocalDate.now())
                .status(WorkoutStatus.ASSIGNED)
                .completionPercentage(0)
                .build();

        return toMemberWorkoutResponse(memberWorkoutRepository.save(assignment));
    }

    @Override
    @Transactional(readOnly = true)
    public List<MemberWorkoutResponse> getMyWorkouts(String memberEmail) {
        User member = findUserByEmail(memberEmail);
        return memberWorkoutRepository.findByMemberId(member.getId()).stream()
                .map(this::toMemberWorkoutResponse)
                .toList();
    }

    @Override
    @Transactional
    public MemberWorkoutResponse updateWorkoutProgress(String memberEmail, Long memberWorkoutId, UpdateWorkoutProgressRequest request) {
        User member = findUserByEmail(memberEmail);
        MemberWorkout mw = memberWorkoutRepository.findById(memberWorkoutId)
                .orElseThrow(() -> new ResourceNotFoundException("Assigned workout not found with id: " + memberWorkoutId));

        if (!mw.getMember().getId().equals(member.getId()) && member.getRole() != Role.ADMIN) {
            throw new UnauthorizedAccessException("You can only update your own assigned workouts");
        }

        if (request.getCompletionPercentage() != null) {
            mw.setCompletionPercentage(request.getCompletionPercentage());
            if (request.getCompletionPercentage() == 100) {
                mw.setStatus(WorkoutStatus.COMPLETED);
            } else if (request.getCompletionPercentage() > 0 && mw.getStatus() == WorkoutStatus.ASSIGNED) {
                mw.setStatus(WorkoutStatus.IN_PROGRESS);
            }
        }
        if (request.getStatus() != null) {
            mw.setStatus(request.getStatus());
            if (request.getStatus() == WorkoutStatus.COMPLETED) {
                mw.setCompletionPercentage(100);
            }
        }

        return toMemberWorkoutResponse(memberWorkoutRepository.save(mw));
    }

    private void verifyPlanOwnership(User actor, WorkoutPlan plan) {
        if (actor.getRole() != Role.ADMIN && !plan.getTrainer().getId().equals(actor.getId())) {
            throw new UnauthorizedAccessException("You do not have permission to modify another trainer's workout plan");
        }
    }

    private User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private WorkoutPlan findPlanById(Long planId) {
        return workoutPlanRepository.findById(planId)
                .orElseThrow(() -> new ResourceNotFoundException("Workout plan not found with id: " + planId));
    }

    private WorkoutPlanResponse toPlanResponse(WorkoutPlan plan) {
        List<ExerciseResponse> exercises = plan.getExercises() == null ? List.of() :
                plan.getExercises().stream().map(this::toExerciseResponse).toList();
        return WorkoutPlanResponse.builder()
                .id(plan.getId())
                .title(plan.getTitle())
                .description(plan.getDescription())
                .difficulty(plan.getDifficulty())
                .duration(plan.getDuration())
                .trainerId(plan.getTrainer().getId())
                .trainerName(plan.getTrainer().getFullName())
                .createdAt(plan.getCreatedAt())
                .exercises(exercises)
                .build();
    }

    private ExerciseResponse toExerciseResponse(Exercise ex) {
        return ExerciseResponse.builder()
                .id(ex.getId())
                .name(ex.getName())
                .description(ex.getDescription())
                .muscleGroup(ex.getMuscleGroup())
                .sets(ex.getSets())
                .repetitions(ex.getRepetitions())
                .duration(ex.getDuration())
                .workoutPlanId(ex.getWorkoutPlan().getId())
                .build();
    }

    private MemberWorkoutResponse toMemberWorkoutResponse(MemberWorkout mw) {
        return MemberWorkoutResponse.builder()
                .id(mw.getId())
                .memberId(mw.getMember().getId())
                .memberName(mw.getMember().getFullName())
                .workoutPlanId(mw.getWorkoutPlan().getId())
                .workoutPlanTitle(mw.getWorkoutPlan().getTitle())
                .difficulty(mw.getWorkoutPlan().getDifficulty().name())
                .duration(mw.getWorkoutPlan().getDuration())
                .assignedDate(mw.getAssignedDate())
                .status(mw.getStatus())
                .completionPercentage(mw.getCompletionPercentage())
                .build();
    }
}
