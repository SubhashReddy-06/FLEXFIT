package com.flexfit.dto;

import com.flexfit.enums.ActivityLevel;
import com.flexfit.enums.FitnessGoal;
import com.flexfit.enums.Gender;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CalorieEstimateResponse {
    private Double bmr;
    private Integer dailyCalorieTarget;
    private ActivityLevel activityLevel;
    private FitnessGoal fitnessGoal;
    private Gender gender;
    private String disclaimer;
}
