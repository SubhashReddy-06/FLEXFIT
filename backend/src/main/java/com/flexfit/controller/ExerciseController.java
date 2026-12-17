package com.flexfit.controller;

import com.flexfit.dto.ApiResponse;
import com.flexfit.dto.ExerciseRequest;
import com.flexfit.dto.ExerciseResponse;
import com.flexfit.service.WorkoutService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/exercises")
@RequiredArgsConstructor
@Tag(name = "Exercises", description = "Manage exercises within workout plans")
public class ExerciseController {

    private final WorkoutService workoutService;

    @PostMapping("/plan/{planId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TRAINER')")
    @Operation(summary = "Add an exercise to a workout plan")
    public ResponseEntity<ApiResponse<ExerciseResponse>> addExercise(
            Authentication auth,
            @PathVariable Long planId,
            @Valid @RequestBody ExerciseRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Exercise added", workoutService.addExercise(auth.getName(), planId, request)));
    }

    @GetMapping("/plan/{planId}")
    @Operation(summary = "Get all exercises for a workout plan")
    public ResponseEntity<ApiResponse<List<ExerciseResponse>>> getExercisesByPlan(@PathVariable Long planId) {
        return ResponseEntity.ok(ApiResponse.success("Exercises fetched", workoutService.getExercisesByPlan(planId)));
    }
}
