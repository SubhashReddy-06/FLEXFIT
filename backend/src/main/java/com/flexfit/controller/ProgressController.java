package com.flexfit.controller;

import com.flexfit.dto.ApiResponse;
import com.flexfit.dto.ProgressRecordRequest;
import com.flexfit.dto.ProgressRecordResponse;
import com.flexfit.dto.ProgressSummaryResponse;
import com.flexfit.service.ProgressService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/progress")
@RequiredArgsConstructor
@Tag(name = "Progress", description = "Weight, BMI, and fitness progress tracking")
public class ProgressController {

    private final ProgressService progressService;

    @PostMapping
    @Operation(summary = "Record a new weight and fitness progress entry")
    public ResponseEntity<ApiResponse<ProgressRecordResponse>> recordProgress(
            Authentication auth,
            @Valid @RequestBody ProgressRecordRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Progress recorded", progressService.recordProgress(auth.getName(), request)));
    }

    @GetMapping("/my")
    @Operation(summary = "Get authenticated member's progress history and weight change")
    public ResponseEntity<ApiResponse<ProgressSummaryResponse>> getMyProgress(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success("Progress summary fetched", progressService.getMyProgress(auth.getName())));
    }

    @GetMapping("/member/{memberId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TRAINER')")
    @Operation(summary = "Get progress summary for a specific member (Admin/Trainer)")
    public ResponseEntity<ApiResponse<ProgressSummaryResponse>> getMemberProgress(@PathVariable Long memberId) {
        return ResponseEntity.ok(ApiResponse.success("Member progress fetched", progressService.getMemberProgress(memberId)));
    }
}
