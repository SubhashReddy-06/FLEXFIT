package com.flexfit.service;

import com.flexfit.dto.TrainerFeedbackRequest;
import com.flexfit.dto.TrainerFeedbackResponse;

import java.util.List;

public interface FeedbackService {
    TrainerFeedbackResponse submitFeedback(String actorEmail, TrainerFeedbackRequest request);
    List<TrainerFeedbackResponse> getFeedbackForTrainer(Long trainerId);
    List<TrainerFeedbackResponse> getMyFeedback(String email);
}
