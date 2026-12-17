package com.flexfit.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NutritionPlanResponse {
    private Long id;
    private String title;
    private String description;
    private Integer dailyCalories;
    private Double protein;
    private Double carbohydrates;
    private Double fats;
    private Long memberId;
    private String memberName;
    private Long trainerId;
    private String trainerName;
}
