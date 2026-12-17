package com.flexfit.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExerciseRequest {
    @NotBlank(message = "Exercise name is required")
    @Size(max = 120, message = "Exercise name must not exceed 120 characters")
    private String name;

    private String description;

    @Size(max = 80, message = "Muscle group must not exceed 80 characters")
    private String muscleGroup;

    @Min(value = 1, message = "Sets must be at least 1")
    private Integer sets;

    @Min(value = 1, message = "Repetitions must be at least 1")
    private Integer repetitions;

    @Min(value = 1, message = "Duration must be at least 1 second")
    private Integer duration;
}
