package com.flexfit.service.impl;

import com.flexfit.dto.TrainerFeedbackRequest;
import com.flexfit.dto.TrainerFeedbackResponse;
import com.flexfit.entity.TrainerFeedback;
import com.flexfit.entity.User;
import com.flexfit.enums.Role;
import com.flexfit.exception.ResourceNotFoundException;
import com.flexfit.repository.TrainerFeedbackRepository;
import com.flexfit.repository.UserRepository;
import com.flexfit.service.FeedbackService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FeedbackServiceImpl implements FeedbackService {

    private final TrainerFeedbackRepository trainerFeedbackRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public TrainerFeedbackResponse submitFeedback(String actorEmail, TrainerFeedbackRequest request) {
        User actor = userRepository.findByEmail(actorEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        User target = userRepository.findById(request.getTargetUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Target user not found with id: " + request.getTargetUserId()));

        User trainer = actor.getRole() == Role.TRAINER ? actor : target;
        User member = actor.getRole() == Role.MEMBER ? actor : target;

        TrainerFeedback feedback = TrainerFeedback.builder()
                .trainer(trainer)
                .member(member)
                .rating(request.getRating())
                .comments(request.getComments())
                .build();

        return toResponse(trainerFeedbackRepository.save(feedback));
    }

    @Override
    @Transactional(readOnly = true)
    public List<TrainerFeedbackResponse> getFeedbackForTrainer(Long trainerId) {
        return trainerFeedbackRepository.findByTrainerId(trainerId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TrainerFeedbackResponse> getMyFeedback(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        List<TrainerFeedback> list = user.getRole() == Role.TRAINER
                ? trainerFeedbackRepository.findByTrainerId(user.getId())
                : trainerFeedbackRepository.findByMemberId(user.getId());
        return list.stream().map(this::toResponse).toList();
    }

    private TrainerFeedbackResponse toResponse(TrainerFeedback f) {
        return TrainerFeedbackResponse.builder()
                .id(f.getId())
                .trainerId(f.getTrainer().getId())
                .trainerName(f.getTrainer().getFullName())
                .memberId(f.getMember().getId())
                .memberName(f.getMember().getFullName())
                .rating(f.getRating())
                .comments(f.getComments())
                .createdAt(f.getCreatedAt())
                .build();
    }
}
