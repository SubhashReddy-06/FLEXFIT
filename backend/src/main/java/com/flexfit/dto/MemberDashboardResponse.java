package com.flexfit.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberDashboardResponse {
    private Double currentWeight;
    private Double currentBmi;
    private String bmiCategory;
    private Integer dailyCalorieTarget;
    private int todayCaloriesConsumed;
    private long assignedWorkoutsCount;
    private long completedWorkoutsCount;
    private long totalAttendanceDays;
    private String activeMembershipPlan;
    private String membershipStatus;
}
