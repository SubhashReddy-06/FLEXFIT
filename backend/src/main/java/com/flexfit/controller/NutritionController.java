package com.flexfit.controller;

import com.flexfit.dto.*;
import com.flexfit.service.NutritionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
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
@RequestMapping("/api/nutrition")
@RequiredArgsConstructor
@Tag(name = "Nutrition", description = "Personalized nutrition plans and daily intake tracking")
public class NutritionController {

    private final NutritionService nutritionService;

    @PostMapping("/plans")
    @PreAuthorize("hasAnyRole('ADMIN', 'TRAINER')")
    @Operation(summary = "Create a nutrition plan for a member")
    public ResponseEntity<ApiResponse<NutritionPlanResponse>> createPlan(
            Authentication auth,
            @Valid @RequestBody NutritionPlanRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Nutrition plan created", nutritionService.createNutritionPlan(auth.getName(), request)));
    }

    @PutMapping("/plans/{planId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TRAINER')")
    @Operation(summary = "Update a nutrition plan (owner or admin only)")
    public ResponseEntity<ApiResponse<NutritionPlanResponse>> updatePlan(
            Authentication auth,
            @PathVariable Long planId,
            @Valid @RequestBody NutritionPlanRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success("Nutrition plan updated",
                nutritionService.updateNutritionPlan(auth.getName(), planId, request)));
    }

    @GetMapping("/plans/my")
    @Operation(summary = "Get nutrition plans assigned to the authenticated member")
    public ResponseEntity<ApiResponse<List<NutritionPlanResponse>>> getMyPlans(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success("Nutrition plans fetched", nutritionService.getMyNutritionPlans(auth.getName())));
    }

    @GetMapping("/plans/trainer")
    @PreAuthorize("hasAnyRole('ADMIN', 'TRAINER')")
    @Operation(summary = "Get nutrition plans created by the authenticated trainer")
    public ResponseEntity<ApiResponse<List<NutritionPlanResponse>>> getTrainerPlans(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success("Trainer nutrition plans fetched", nutritionService.getTrainerNutritionPlans(auth.getName())));
    }

    @PostMapping("/logs")
    @Operation(summary = "Log daily calorie and macronutrient intake")
    public ResponseEntity<ApiResponse<NutritionLogResponse>> logNutrition(
            Authentication auth,
            @Valid @RequestBody NutritionLogRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Nutrition log recorded", nutritionService.logNutrition(auth.getName(), request)));
    }

    @GetMapping("/summary")
    @Operation(summary = "Get daily nutrition consumption summary vs. targets")
    public ResponseEntity<ApiResponse<DailyNutritionSummaryResponse>> getDailySummary(
            Authentication auth,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return ResponseEntity.ok(ApiResponse.success("Daily nutrition summary fetched",
                nutritionService.getDailySummary(auth.getName(), date)));
    }
}
