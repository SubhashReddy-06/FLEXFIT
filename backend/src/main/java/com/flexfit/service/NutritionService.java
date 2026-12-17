package com.flexfit.service;

import com.flexfit.dto.*;
import java.time.LocalDate;
import java.util.List;

public interface NutritionService {
    NutritionPlanResponse createNutritionPlan(String trainerEmail, NutritionPlanRequest request);
    NutritionPlanResponse updateNutritionPlan(String trainerEmail, Long planId, NutritionPlanRequest request);
    List<NutritionPlanResponse> getMyNutritionPlans(String memberEmail);
    List<NutritionPlanResponse> getTrainerNutritionPlans(String trainerEmail);
    NutritionLogResponse logNutrition(String memberEmail, NutritionLogRequest request);
    DailyNutritionSummaryResponse getDailySummary(String memberEmail, LocalDate date);
}
