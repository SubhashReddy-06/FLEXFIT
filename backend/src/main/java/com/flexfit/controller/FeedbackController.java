package com.flexfit.controller;

import com.flexfit.dto.ApiResponse;
import com.flexfit.dto.TrainerFeedbackRequest;
import com.flexfit.dto.TrainerFeedbackResponse;
import com.flexfit.service.FeedbackService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/feedback")
@RequiredArgsConstructor
@Tag(name = "Feedback", description = "Trainer and member feedback")
public class FeedbackController {

    private final FeedbackService feedbackService;

    @PostMapping
    @Operation(summary = "Submit feedback (member->trainer or trainer->member)")
    public ResponseEntity<ApiResponse<TrainerFeedbackResponse>> submitFeedback(
            Authentication auth,
            @Valid @RequestBody TrainerFeedbackRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Feedback submitted", feedbackService.submitFeedback(auth.getName(), request)));
    }

    @GetMapping("/trainer/{trainerId}")
    @Operation(summary = "Get all feedback for a specific trainer")
    public ResponseEntity<ApiResponse<List<TrainerFeedbackResponse>>> getTrainerFeedback(@PathVariable Long trainerId) {
        return ResponseEntity.ok(ApiResponse.success("Trainer feedback fetched", feedbackService.getFeedbackForTrainer(trainerId)));
    }

    @GetMapping("/my")
    @Operation(summary = "Get feedback associated with the authenticated user")
    public ResponseEntity<ApiResponse<List<TrainerFeedbackResponse>>> getMyFeedback(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success("Feedback fetched", feedbackService.getMyFeedback(auth.getName())));
    }
}
