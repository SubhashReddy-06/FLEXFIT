package com.flexfit.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssignWorkoutRequest {
    @NotNull(message = "Member ID is required")
    private Long memberId;

    @NotNull(message = "Workout plan ID is required")
    private Long workoutPlanId;

    private LocalDate assignedDate;
}
