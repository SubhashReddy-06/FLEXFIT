package com.flexfit.dto;

import com.flexfit.enums.AttendanceStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceRequest {
    private Long memberId;
    private LocalDate attendanceDate;
    private AttendanceStatus status;
}
