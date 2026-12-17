package com.flexfit.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProgressSummaryResponse {
    private Double startingWeight;
    private Double currentWeight;
    private Double weightChange;
    private Double currentBmi;
    private List<ProgressRecordResponse> history;
}
