package com.flexfit.service;

import com.flexfit.dto.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AdminService {
    AdminDashboardResponse getDashboardSummary();
    Page<UserResponse> getAllMembers(Pageable pageable);
    Page<UserResponse> getAllTrainers(Pageable pageable);
    UserResponse registerTrainer(RegisterRequest request);
    UserResponse toggleUserStatus(Long userId, boolean active);
    Page<WorkoutPlanResponse> getAllWorkoutPlans(Pageable pageable);
    Page<AttendanceResponse> getAllAttendance(Pageable pageable);
}
