package com.flexfit.controller;

import com.flexfit.dto.*;
import com.flexfit.service.AdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
@Tag(name = "Admin", description = "Platform administration, statistics, and user management")
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/dashboard")
    @Operation(summary = "Get platform-wide aggregated statistics")
    public ResponseEntity<ApiResponse<AdminDashboardResponse>> getDashboard() {
        return ResponseEntity.ok(ApiResponse.success("Admin dashboard fetched", adminService.getDashboardSummary()));
    }

    @GetMapping("/members")
    @Operation(summary = "List all registered members (paginated)")
    public ResponseEntity<ApiResponse<Page<UserResponse>>> getAllMembers(Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success("Members fetched", adminService.getAllMembers(pageable)));
    }

    @GetMapping("/trainers")
    @Operation(summary = "List all registered trainers (paginated)")
    public ResponseEntity<ApiResponse<Page<UserResponse>>> getAllTrainers(Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success("Trainers fetched", adminService.getAllTrainers(pageable)));
    }

    @PostMapping("/trainers")
    @Operation(summary = "Register a new trainer")
    public ResponseEntity<ApiResponse<UserResponse>> registerTrainer(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Trainer registered successfully", adminService.registerTrainer(request)));
    }

    @PatchMapping("/users/{userId}/status")
    @Operation(summary = "Activate or deactivate a user account")
    public ResponseEntity<ApiResponse<UserResponse>> toggleUserStatus(
            @PathVariable Long userId,
            @RequestParam boolean active
    ) {
        return ResponseEntity.ok(ApiResponse.success("User status updated", adminService.toggleUserStatus(userId, active)));
    }

    @GetMapping("/workouts")
    @Operation(summary = "View all workout plans across the platform")
    public ResponseEntity<ApiResponse<Page<WorkoutPlanResponse>>> getAllWorkouts(Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success("Workout plans fetched", adminService.getAllWorkoutPlans(pageable)));
    }

    @GetMapping("/attendance")
    @Operation(summary = "View all attendance records")
    public ResponseEntity<ApiResponse<Page<AttendanceResponse>>> getAllAttendance(Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success("Attendance records fetched", adminService.getAllAttendance(pageable)));
    }
}
