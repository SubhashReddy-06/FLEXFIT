package com.flexfit.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NutritionPlanRequest {
    @NotBlank(message = "Title is required")
    @Size(max = 150, message = "Title must not exceed 150 characters")
    private String title;

    private String description;

    @Min(value = 500, message = "Daily calories must be at least 500")
    private Integer dailyCalories;

    @Min(value = 0, message = "Protein cannot be negative")
    private Double protein;

    @Min(value = 0, message = "Carbohydrates cannot be negative")
    private Double carbohydrates;

    @Min(value = 0, message = "Fats cannot be negative")
    private Double fats;

    @NotNull(message = "Member ID is required")
    private Long memberId;
}
