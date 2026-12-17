package com.flexfit.controller;

import com.flexfit.dto.ApiResponse;
import com.flexfit.dto.AttendanceRequest;
import com.flexfit.dto.AttendanceResponse;
import com.flexfit.dto.AttendanceStatsResponse;
import com.flexfit.service.AttendanceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/attendance")
@RequiredArgsConstructor
@Tag(name = "Attendance", description = "Member check-in, history, and daily attendance statistics")
public class AttendanceController {

    private final AttendanceService attendanceService;

    @PostMapping("/check-in")
    @Operation(summary = "Record member check-in (prevents duplicate check-in on the same date)")
    public ResponseEntity<ApiResponse<AttendanceResponse>> checkIn(
            Authentication auth,
            @RequestBody(required = false) AttendanceRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Check-in recorded", attendanceService.checkIn(auth.getName(), request)));
    }

    @GetMapping("/my")
    @Operation(summary = "Get authenticated member's attendance history")
    public ResponseEntity<ApiResponse<List<AttendanceResponse>>> getMyAttendance(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success("Attendance history fetched", attendanceService.getMyAttendance(auth.getName())));
    }

    @GetMapping("/member/{memberId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TRAINER')")
    @Operation(summary = "Get attendance history for a specific member (Admin/Trainer)")
    public ResponseEntity<ApiResponse<List<AttendanceResponse>>> getMemberAttendance(@PathVariable Long memberId) {
        return ResponseEntity.ok(ApiResponse.success("Member attendance fetched", attendanceService.getMemberAttendance(memberId)));
    }

    @GetMapping("/stats")
    @PreAuthorize("hasAnyRole('ADMIN', 'TRAINER')")
    @Operation(summary = "Get daily attendance statistics")
    public ResponseEntity<ApiResponse<AttendanceStatsResponse>> getDailyStats(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return ResponseEntity.ok(ApiResponse.success("Attendance stats fetched", attendanceService.getDailyStats(date)));
    }
}
