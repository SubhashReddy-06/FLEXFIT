package com.flexfit.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrainerProfileRequest {
    private String fullName;
    private String phoneNumber;
    @Size(max = 150, message = "Specialization must not exceed 150 characters")
    private String specialization;
    @Min(value = 0, message = "Experience cannot be negative")
    private Integer experience;
    @Size(max = 200, message = "Certification must not exceed 200 characters")
    private String certification;
    private String bio;
}
