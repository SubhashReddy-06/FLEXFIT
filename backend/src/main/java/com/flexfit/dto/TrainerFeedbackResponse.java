package com.flexfit.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrainerFeedbackResponse {
    private Long id;
    private Long trainerId;
    private String trainerName;
    private Long memberId;
    private String memberName;
    private Integer rating;
    private String comments;
    private LocalDateTime createdAt;
}
