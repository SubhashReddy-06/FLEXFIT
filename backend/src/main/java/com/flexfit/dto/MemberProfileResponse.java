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
public class MemberProfileResponse {
    private Long id;
    private Long userId;
    private String fullName;
    private String email;
    private String phoneNumber;
    private boolean active;
    private Integer age;
    private Gender gender;
    private Double height;
    private Double weight;
    private FitnessGoal fitnessGoal;
    private ActivityLevel activityLevel;
    private Double bmi;
    private String bmiCategory;
    private Integer dailyCalorieTarget;
}
