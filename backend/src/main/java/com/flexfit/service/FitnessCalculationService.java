package com.flexfit.service;

import com.flexfit.dto.BmiResponse;
import com.flexfit.dto.CalorieEstimateResponse;
import com.flexfit.enums.ActivityLevel;
import com.flexfit.enums.FitnessGoal;
import com.flexfit.enums.Gender;
import com.flexfit.exception.BadRequestException;
import org.springframework.stereotype.Service;

@Service
public class FitnessCalculationService {

    private static final String CALORIE_DISCLAIMER =
            "This daily calorie target is an estimate based on the Mifflin-St Jeor equation and is not medical advice.";

    public BmiResponse calculateBmi(Double weightKg, Double heightCm) {
        if (weightKg == null || heightCm == null || weightKg <= 0 || heightCm <= 0) {
            throw new BadRequestException("Weight and height must be positive numbers to calculate BMI");
        }
        double heightMeters = heightCm / 100.0;
        double rawBmi = weightKg / (heightMeters * heightMeters);
        double roundedBmi = Math.round(rawBmi * 100.0) / 100.0;

        return BmiResponse.builder()
                .weightKg(weightKg)
                .heightCm(heightCm)
                .bmi(roundedBmi)
                .category(classifyBmi(roundedBmi))
                .build();
    }

    public String classifyBmi(Double bmi) {
        if (bmi == null) {
            return "Unknown";
        }
        if (bmi < 18.5) {
            return "Underweight";
        } else if (bmi < 25.0) {
            return "Normal weight";
        } else if (bmi < 30.0) {
            return "Overweight";
        } else {
            return "Obesity";
        }
    }

    /**
     * Calculates BMR using the Mifflin-St Jeor equation and applies activity level and fitness goal adjustments.
     */
    public CalorieEstimateResponse estimateDailyCalories(
            Double weightKg,
            Double heightCm,
            Integer age,
            Gender gender,
            ActivityLevel activityLevel,
            FitnessGoal fitnessGoal
    ) {
        if (weightKg == null || heightCm == null || age == null || gender == null) {
            throw new BadRequestException("Weight, height, age, and gender are required for calorie estimation");
        }

        double baseBmr = (10.0 * weightKg) + (6.25 * heightCm) - (5.0 * age);
        double bmr = switch (gender) {
            case MALE -> baseBmr + 5.0;
            case FEMALE -> baseBmr - 161.0;
            case OTHER -> baseBmr - 78.0;
        };

        ActivityLevel effectiveActivity = activityLevel != null ? activityLevel : ActivityLevel.MODERATELY_ACTIVE;
        double activityMultiplier = switch (effectiveActivity) {
            case SEDENTARY -> 1.2;
            case LIGHTLY_ACTIVE -> 1.375;
            case MODERATELY_ACTIVE -> 1.55;
            case VERY_ACTIVE -> 1.725;
            case EXTRA_ACTIVE -> 1.9;
        };

        double tdee = bmr * activityMultiplier;
        FitnessGoal effectiveGoal = fitnessGoal != null ? fitnessGoal : FitnessGoal.GENERAL_FITNESS;
        double goalAdjusted = switch (effectiveGoal) {
            case WEIGHT_LOSS -> tdee - 500.0;
            case MUSCLE_GAIN -> tdee + 300.0;
            case ENDURANCE, FLEXIBILITY, GENERAL_FITNESS -> tdee;
        };

        int dailyTarget = (int) Math.max(1200, Math.round(goalAdjusted));

        return CalorieEstimateResponse.builder()
                .bmr(Math.round(bmr * 100.0) / 100.0)
                .dailyCalorieTarget(dailyTarget)
                .activityLevel(effectiveActivity)
                .fitnessGoal(effectiveGoal)
                .gender(gender)
                .disclaimer(CALORIE_DISCLAIMER)
                .build();
    }
}
