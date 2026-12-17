package com.flexfit.controller;

import com.flexfit.dto.*;
import com.flexfit.service.MemberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/members")
@PreAuthorize("hasAnyRole('ADMIN', 'TRAINER', 'MEMBER')")
@RequiredArgsConstructor
@Tag(name = "Members", description = "Member profile, BMI, and daily calorie estimation")
public class MemberController {

    private final MemberService memberService;

    @GetMapping("/profile")
    @Operation(summary = "Get authenticated member's profile")
    public ResponseEntity<ApiResponse<MemberProfileResponse>> getProfile(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success("Member profile fetched", memberService.getProfile(auth.getName())));
    }

    @PutMapping("/profile")
    @Operation(summary = "Update authenticated member's profile and recalculate BMI/calories")
    public ResponseEntity<ApiResponse<MemberProfileResponse>> updateProfile(
            Authentication auth,
            @Valid @RequestBody MemberProfileRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success("Member profile updated", memberService.updateProfile(auth.getName(), request)));
    }

    @GetMapping("/bmi")
    @Operation(summary = "Calculate BMI and classification for authenticated member")
    public ResponseEntity<ApiResponse<BmiResponse>> getBmi(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success("BMI calculated", memberService.getBmi(auth.getName())));
    }

    @GetMapping("/calories")
    @Operation(summary = "Estimate daily calorie target using Mifflin-St Jeor equation")
    public ResponseEntity<ApiResponse<CalorieEstimateResponse>> getCalorieEstimate(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success("Daily calorie estimate calculated", memberService.getCalorieEstimate(auth.getName())));
    }
}
