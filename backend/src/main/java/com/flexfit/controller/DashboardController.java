package com.flexfit.controller;

import com.flexfit.dto.ApiResponse;
import com.flexfit.dto.MemberDashboardResponse;
import com.flexfit.dto.TrainerDashboardResponse;
import com.flexfit.service.MemberService;
import com.flexfit.service.TrainerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboard", description = "Role-specific dashboard summary endpoints")
public class DashboardController {

    private final MemberService memberService;
    private final TrainerService trainerService;

    @GetMapping("/member")
    @PreAuthorize("hasAnyRole('ADMIN', 'MEMBER')")
    @Operation(summary = "Get member dashboard summary")
    public ResponseEntity<ApiResponse<MemberDashboardResponse>> getMemberDashboard(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success("Member dashboard fetched", memberService.getDashboard(auth.getName())));
    }

    @GetMapping("/trainer")
    @PreAuthorize("hasAnyRole('ADMIN', 'TRAINER')")
    @Operation(summary = "Get trainer dashboard summary")
    public ResponseEntity<ApiResponse<TrainerDashboardResponse>> getTrainerDashboard(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success("Trainer dashboard fetched", trainerService.getDashboard(auth.getName())));
    }
}
