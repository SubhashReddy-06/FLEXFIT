package com.flexfit.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NutritionLogResponse {
    private Long id;
    private Long memberId;
    private LocalDate logDate;
    private String mealName;
    private Integer calories;
    private Double protein;
    private Double carbohydrates;
    private Double fats;
}
