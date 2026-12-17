package com.flexfit.controller;

import com.flexfit.dto.*;
import com.flexfit.service.WorkoutService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/workouts")
@RequiredArgsConstructor
@Tag(name = "Workouts", description = "Workout plans, assignments, and completion tracking")
public class WorkoutPlanController {

    private final WorkoutService workoutService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TRAINER')")
    @Operation(summary = "Create a new workout plan")
    public ResponseEntity<ApiResponse<WorkoutPlanResponse>> createPlan(
            Authentication auth,
            @Valid @RequestBody WorkoutPlanRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Workout plan created", workoutService.createWorkoutPlan(auth.getName(), request)));
    }

    @PutMapping("/{planId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TRAINER')")
    @Operation(summary = "Update a workout plan (owner or admin only)")
    public ResponseEntity<ApiResponse<WorkoutPlanResponse>> updatePlan(
            Authentication auth,
            @PathVariable Long planId,
            @Valid @RequestBody WorkoutPlanRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success("Workout plan updated", workoutService.updateWorkoutPlan(auth.getName(), planId, request)));
    }

    @DeleteMapping("/{planId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TRAINER')")
    @Operation(summary = "Delete a workout plan (owner or admin only)")
    public ResponseEntity<ApiResponse<Void>> deletePlan(Authentication auth, @PathVariable Long planId) {
        workoutService.deleteWorkoutPlan(auth.getName(), planId);
        return ResponseEntity.ok(ApiResponse.success("Workout plan deleted"));
    }

    @GetMapping
    @Operation(summary = "List all workout plans (paginated)")
    public ResponseEntity<ApiResponse<Page<WorkoutPlanResponse>>> getPlans(Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success("Workout plans fetched", workoutService.getWorkoutPlans(pageable)));
    }

    @GetMapping("/{planId}")
    @Operation(summary = "Get workout plan details by ID")
    public ResponseEntity<ApiResponse<WorkoutPlanResponse>> getPlanById(@PathVariable Long planId) {
        return ResponseEntity.ok(ApiResponse.success("Workout plan fetched", workoutService.getWorkoutPlanById(planId)));
    }

    @PostMapping("/assign")
    @PreAuthorize("hasAnyRole('ADMIN', 'TRAINER')")
    @Operation(summary = "Assign a workout plan to a member")
    public ResponseEntity<ApiResponse<MemberWorkoutResponse>> assignWorkout(
            Authentication auth,
            @Valid @RequestBody AssignWorkoutRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Workout assigned", workoutService.assignWorkout(auth.getName(), request)));
    }

    @GetMapping("/my")
    @Operation(summary = "Get workouts assigned to the authenticated member")
    public ResponseEntity<ApiResponse<List<MemberWorkoutResponse>>> getMyWorkouts(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success("Assigned workouts fetched", workoutService.getMyWorkouts(auth.getName())));
    }

    @PatchMapping("/my/{memberWorkoutId}")
    @Operation(summary = "Update completion percentage or status of an assigned workout")
    public ResponseEntity<ApiResponse<MemberWorkoutResponse>> updateProgress(
            Authentication auth,
            @PathVariable Long memberWorkoutId,
            @Valid @RequestBody UpdateWorkoutProgressRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success("Workout progress updated",
                workoutService.updateWorkoutProgress(auth.getName(), memberWorkoutId, request)));
    }
}
