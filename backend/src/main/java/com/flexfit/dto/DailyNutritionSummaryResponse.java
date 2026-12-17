package com.flexfit.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DailyNutritionSummaryResponse {
    private LocalDate date;
    private int totalCaloriesConsumed;
    private double totalProteinConsumed;
    private double totalCarbsConsumed;
    private double totalFatsConsumed;
    private Integer targetCalories;
    private Double targetProtein;
    private Double targetCarbs;
    private Double targetFats;
    private Integer remainingCalories;
    private List<NutritionLogResponse> logs;
}
