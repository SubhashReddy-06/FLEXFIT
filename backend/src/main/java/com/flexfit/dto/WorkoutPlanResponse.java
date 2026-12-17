package com.flexfit.dto;

import com.flexfit.enums.DifficultyLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkoutPlanResponse {
    private Long id;
    private String title;
    private String description;
    private DifficultyLevel difficulty;
    private Integer duration;
    private Long trainerId;
    private String trainerName;
    private LocalDateTime createdAt;
    private List<ExerciseResponse> exercises;
}
