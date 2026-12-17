package com.flexfit.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExerciseResponse {
    private Long id;
    private String name;
    private String description;
    private String muscleGroup;
    private Integer sets;
    private Integer repetitions;
    private Integer duration;
    private Long workoutPlanId;
}
