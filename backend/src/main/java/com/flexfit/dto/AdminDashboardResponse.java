package com.flexfit.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminDashboardResponse {
    private long totalMembers;
    private long totalTrainers;
    private long activeMemberships;
    private long expiredMemberships;
    private BigDecimal totalRevenue;
    private long totalWorkoutPlans;
    private long todayAttendanceCount;
}
