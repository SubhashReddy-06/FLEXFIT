package com.flexfit.service;

import com.flexfit.dto.*;

public interface MemberService {
    MemberProfileResponse getProfile(String email);
    MemberProfileResponse updateProfile(String email, MemberProfileRequest request);
    BmiResponse getBmi(String email);
    CalorieEstimateResponse getCalorieEstimate(String email);
    MemberDashboardResponse getDashboard(String email);
}
