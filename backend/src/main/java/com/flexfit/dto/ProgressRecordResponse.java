package com.flexfit.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProgressRecordResponse {
    private Long id;
    private Long memberId;
    private LocalDate recordedDate;
    private Double weight;
    private Double bmi;
    private String notes;
}
