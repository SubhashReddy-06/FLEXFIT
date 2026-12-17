package com.flexfit.dto;

import com.flexfit.enums.WorkoutStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberWorkoutResponse {
    private Long id;
    private Long memberId;
    private String memberName;
    private Long workoutPlanId;
    private String workoutPlanTitle;
    private String difficulty;
    private Integer duration;
    private LocalDate assignedDate;
    private WorkoutStatus status;
    private Integer completionPercentage;
}
