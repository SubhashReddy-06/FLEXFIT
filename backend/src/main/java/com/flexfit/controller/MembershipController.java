package com.flexfit.controller;

import com.flexfit.dto.ApiResponse;
import com.flexfit.dto.MembershipReportResponse;
import com.flexfit.dto.MembershipRequest;
import com.flexfit.dto.MembershipResponse;
import com.flexfit.service.MembershipService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/memberships")
@RequiredArgsConstructor
@Tag(name = "Memberships", description = "Membership creation, renewal, expiration, and reporting")
public class MembershipController {

    private final MembershipService membershipService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a membership record (Admin only)")
    public ResponseEntity<ApiResponse<MembershipResponse>> createMembership(@Valid @RequestBody MembershipRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Membership created", membershipService.createMembership(request)));
    }

    @PatchMapping("/{membershipId}/renew")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Renew a membership by adding months (Admin only)")
    public ResponseEntity<ApiResponse<MembershipResponse>> renewMembership(
            @PathVariable Long membershipId,
            @RequestParam(defaultValue = "1") Integer durationMonths
    ) {
        return ResponseEntity.ok(ApiResponse.success("Membership renewed",
                membershipService.renewMembership(membershipId, durationMonths)));
    }

    @PatchMapping("/{membershipId}/expire")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Mark a membership as expired (Admin only)")
    public ResponseEntity<ApiResponse<MembershipResponse>> expireMembership(@PathVariable Long membershipId) {
        return ResponseEntity.ok(ApiResponse.success("Membership expired", membershipService.expireMembership(membershipId)));
    }

    @GetMapping("/my")
    @Operation(summary = "Get authenticated member's membership history")
    public ResponseEntity<ApiResponse<List<MembershipResponse>>> getMyMemberships(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success("Memberships fetched", membershipService.getMyMemberships(auth.getName())));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "List all memberships (Admin only, paginated)")
    public ResponseEntity<ApiResponse<Page<MembershipResponse>>> getAllMemberships(Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success("All memberships fetched", membershipService.getAllMemberships(pageable)));
    }

    @GetMapping("/report")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get membership summary and recorded revenue report (Admin only)")
    public ResponseEntity<ApiResponse<MembershipReportResponse>> getReport() {
        return ResponseEntity.ok(ApiResponse.success("Membership report fetched", membershipService.getMembershipReport()));
    }
}
