package com.flexfit.dto;

import com.flexfit.enums.AttendanceStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceResponse {
    private Long id;
    private Long memberId;
    private String memberName;
    private LocalDate attendanceDate;
    private LocalTime checkInTime;
    private AttendanceStatus status;
}
