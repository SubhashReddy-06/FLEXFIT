package com.flexfit.service;

import com.flexfit.dto.AttendanceRequest;
import com.flexfit.dto.AttendanceResponse;
import com.flexfit.dto.AttendanceStatsResponse;

import java.time.LocalDate;
import java.util.List;

public interface AttendanceService {
    AttendanceResponse checkIn(String memberEmail, AttendanceRequest request);
    List<AttendanceResponse> getMyAttendance(String memberEmail);
    List<AttendanceResponse> getMemberAttendance(Long memberId);
    AttendanceStatsResponse getDailyStats(LocalDate date);
}
