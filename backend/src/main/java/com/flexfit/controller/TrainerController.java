package com.flexfit.controller;

import com.flexfit.dto.*;
import com.flexfit.service.TrainerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/trainers")
@PreAuthorize("hasAnyRole('ADMIN', 'TRAINER')")
@RequiredArgsConstructor
@Tag(name = "Trainers", description = "Trainer profile and assigned member management")
public class TrainerController {

    private final TrainerService trainerService;

    @GetMapping("/profile")
    @Operation(summary = "Get authenticated trainer's profile")
    public ResponseEntity<ApiResponse<TrainerProfileResponse>> getProfile(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success("Trainer profile fetched", trainerService.getProfile(auth.getName())));
    }

    @PutMapping("/profile")
    @Operation(summary = "Update authenticated trainer's profile")
    public ResponseEntity<ApiResponse<TrainerProfileResponse>> updateProfile(
            Authentication auth,
            @Valid @RequestBody TrainerProfileRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success("Trainer profile updated", trainerService.updateProfile(auth.getName(), request)));
    }

    @GetMapping("/assigned-members")
    @Operation(summary = "View members assigned to the authenticated trainer")
    public ResponseEntity<ApiResponse<List<MemberProfileResponse>>> getAssignedMembers(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success("Assigned members fetched", trainerService.getAssignedMembers(auth.getName())));
    }
}
