package com.flexfit.service;

import com.flexfit.dto.BmiResponse;
import com.flexfit.dto.CalorieEstimateResponse;
import com.flexfit.enums.ActivityLevel;
import com.flexfit.enums.FitnessGoal;
import com.flexfit.enums.Gender;
import com.flexfit.exception.BadRequestException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FitnessCalculationServiceTest {

    private final FitnessCalculationService service = new FitnessCalculationService();

    @Test
    void calculateBmi_normalWeight_returnsExpectedValueAndCategory() {
        BmiResponse response = service.calculateBmi(70.0, 175.0);
        assertEquals(22.86, response.getBmi());
        assertEquals("Normal weight", response.getCategory());
    }

    @Test
    void calculateBmi_invalidInput_throwsBadRequest() {
        assertThrows(BadRequestException.class, () -> service.calculateBmi(-5.0, 175.0));
    }

    @Test
    void estimateDailyCalories_maleWeightLoss_returnsAdjustedTargetAndDisclaimer() {
        CalorieEstimateResponse response = service.estimateDailyCalories(
                80.0, 180.0, 28, Gender.MALE, ActivityLevel.MODERATELY_ACTIVE, FitnessGoal.WEIGHT_LOSS
        );
        assertTrue(response.getBmr() > 1700);
        assertTrue(response.getDailyCalorieTarget() >= 1200);
        assertNotNull(response.getDisclaimer());
    }
}
