package com.flexfit.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrainerDashboardResponse {
    private long totalWorkoutPlans;
    private long assignedMembersCount;
    private long nutritionPlansCreated;
    private double averageRating;
}
