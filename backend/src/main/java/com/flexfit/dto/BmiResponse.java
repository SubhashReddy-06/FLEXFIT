package com.flexfit.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BmiResponse {
    private Double weightKg;
    private Double heightCm;
    private Double bmi;
    private String category;
}
