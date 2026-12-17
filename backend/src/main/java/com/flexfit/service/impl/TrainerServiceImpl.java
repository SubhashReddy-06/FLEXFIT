package com.flexfit.service.impl;

import com.flexfit.dto.*;
import com.flexfit.entity.*;
import com.flexfit.exception.ResourceNotFoundException;
import com.flexfit.repository.*;
import com.flexfit.service.FitnessCalculationService;
import com.flexfit.service.TrainerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class TrainerServiceImpl implements TrainerService {

    private final UserRepository userRepository;
    private final TrainerProfileRepository trainerProfileRepository;
    private final MemberProfileRepository memberProfileRepository;
    private final WorkoutPlanRepository workoutPlanRepository;
    private final MemberWorkoutRepository memberWorkoutRepository;
    private final NutritionPlanRepository nutritionPlanRepository;
    private final TrainerFeedbackRepository trainerFeedbackRepository;
    private final FitnessCalculationService fitnessCalculationService;

    @Override
    @Transactional(readOnly = true)
    public TrainerProfileResponse getProfile(String email) {
        User user = findUserByEmail(email);
        TrainerProfile profile = trainerProfileRepository.findByUserId(user.getId())
                .orElseGet(() -> trainerProfileRepository.save(TrainerProfile.builder().user(user).build()));
        return toResponse(user, profile);
    }

    @Override
    @Transactional
    public TrainerProfileResponse updateProfile(String email, TrainerProfileRequest request) {
        User user = findUserByEmail(email);
        if (request.getFullName() != null && !request.getFullName().isBlank()) {
            user.setFullName(request.getFullName().trim());
        }
        if (request.getPhoneNumber() != null) {
            user.setPhoneNumber(request.getPhoneNumber().trim());
        }
        userRepository.save(user);

        TrainerProfile profile = trainerProfileRepository.findByUserId(user.getId())
                .orElseGet(() -> TrainerProfile.builder().user(user).build());
        if (request.getSpecialization() != null) profile.setSpecialization(request.getSpecialization());
        if (request.getExperience() != null) profile.setExperience(request.getExperience());
        if (request.getCertification() != null) profile.setCertification(request.getCertification());
        if (request.getBio() != null) profile.setBio(request.getBio());

        TrainerProfile saved = trainerProfileRepository.save(profile);
        return toResponse(user, saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MemberProfileResponse> getAssignedMembers(String email) {
        User trainer = findUserByEmail(email);
        Set<User> assignedMembers = new LinkedHashSet<>();

        List<WorkoutPlan> trainerPlans = workoutPlanRepository.findByTrainerId(trainer.getId());
        Set<Long> planIds = trainerPlans.stream().map(WorkoutPlan::getId).collect(java.util.stream.Collectors.toSet());

        memberWorkoutRepository.findAll().stream()
                .filter(mw -> planIds.contains(mw.getWorkoutPlan().getId()))
                .forEach(mw -> assignedMembers.add(mw.getMember()));

        nutritionPlanRepository.findByTrainerId(trainer.getId())
                .forEach(np -> assignedMembers.add(np.getMember()));

        return assignedMembers.stream().map(member -> {
            MemberProfile mp = memberProfileRepository.findByUserId(member.getId()).orElse(null);
            return MemberProfileResponse.builder()
                    .id(mp != null ? mp.getId() : null)
                    .userId(member.getId())
                    .fullName(member.getFullName())
                    .email(member.getEmail())
                    .phoneNumber(member.getPhoneNumber())
                    .active(member.isActive())
                    .age(mp != null ? mp.getAge() : null)
                    .gender(mp != null ? mp.getGender() : null)
                    .height(mp != null ? mp.getHeight() : null)
                    .weight(mp != null ? mp.getWeight() : null)
                    .fitnessGoal(mp != null ? mp.getFitnessGoal() : null)
                    .activityLevel(mp != null ? mp.getActivityLevel() : null)
                    .bmi(mp != null ? mp.getBmi() : null)
                    .bmiCategory(mp != null && mp.getBmi() != null ? fitnessCalculationService.classifyBmi(mp.getBmi()) : null)
                    .dailyCalorieTarget(mp != null ? mp.getDailyCalorieTarget() : null)
                    .build();
        }).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public TrainerDashboardResponse getDashboard(String email) {
        User trainer = findUserByEmail(email);
        long totalPlans = workoutPlanRepository.findByTrainerId(trainer.getId()).size();
        long assignedMembersCount = getAssignedMembers(email).size();
        long nutritionPlans = nutritionPlanRepository.findByTrainerId(trainer.getId()).size();
        List<TrainerFeedback> feedbacks = trainerFeedbackRepository.findByTrainerId(trainer.getId());
        double avgRating = feedbacks.isEmpty() ? 0.0 :
                Math.round(feedbacks.stream().mapToInt(TrainerFeedback::getRating).average().orElse(0.0) * 100.0) / 100.0;

        return TrainerDashboardResponse.builder()
                .totalWorkoutPlans(totalPlans)
                .assignedMembersCount(assignedMembersCount)
                .nutritionPlansCreated(nutritionPlans)
                .averageRating(avgRating)
                .build();
    }

    private User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Trainer not found"));
    }

    private TrainerProfileResponse toResponse(User user, TrainerProfile profile) {
        return TrainerProfileResponse.builder()
                .id(profile.getId())
                .userId(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .active(user.isActive())
                .specialization(profile.getSpecialization())
                .experience(profile.getExperience())
                .certification(profile.getCertification())
                .bio(profile.getBio())
                .build();
    }
}
