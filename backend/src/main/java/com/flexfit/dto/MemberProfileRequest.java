package com.flexfit.dto;

import com.flexfit.enums.ActivityLevel;
import com.flexfit.enums.FitnessGoal;
import com.flexfit.enums.Gender;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberProfileRequest {
    private String fullName;
    private String phoneNumber;
    @Min(value = 10, message = "Age must be at least 10")
    @Max(value = 120, message = "Age must not exceed 120")
    private Integer age;
    private Gender gender;
    @DecimalMin(value = "50.0", message = "Height must be at least 50 cm")
    private Double height;
    @DecimalMin(value = "20.0", message = "Weight must be at least 20 kg")
    private Double weight;
    private FitnessGoal fitnessGoal;
    private ActivityLevel activityLevel;
}
