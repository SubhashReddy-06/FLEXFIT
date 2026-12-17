package com.flexfit.service;

import com.flexfit.dto.*;
import java.util.List;

public interface TrainerService {
    TrainerProfileResponse getProfile(String email);
    TrainerProfileResponse updateProfile(String email, TrainerProfileRequest request);
    List<MemberProfileResponse> getAssignedMembers(String email);
    TrainerDashboardResponse getDashboard(String email);
}
