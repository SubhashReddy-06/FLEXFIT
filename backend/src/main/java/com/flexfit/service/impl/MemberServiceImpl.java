package com.flexfit.service.impl;

import com.flexfit.dto.*;
import com.flexfit.entity.*;
import com.flexfit.enums.MembershipStatus;
import com.flexfit.enums.WorkoutStatus;
import com.flexfit.exception.ResourceNotFoundException;
import com.flexfit.repository.*;
import com.flexfit.service.FitnessCalculationService;
import com.flexfit.service.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MemberServiceImpl implements MemberService {

    private final UserRepository userRepository;
    private final MemberProfileRepository memberProfileRepository;
    private final MemberWorkoutRepository memberWorkoutRepository;
    private final NutritionLogRepository nutritionLogRepository;
    private final AttendanceRepository attendanceRepository;
    private final MembershipRepository membershipRepository;
    private final FitnessCalculationService fitnessCalculationService;

    @Override
    @Transactional(readOnly = true)
    public MemberProfileResponse getProfile(String email) {
        User user = findUserByEmail(email);
        MemberProfile profile = memberProfileRepository.findByUserId(user.getId())
                .orElseGet(() -> memberProfileRepository.save(MemberProfile.builder().user(user).build()));
        return toResponse(user, profile);
    }

    @Override
    @Transactional
    public MemberProfileResponse updateProfile(String email, MemberProfileRequest request) {
        User user = findUserByEmail(email);
        if (request.getFullName() != null && !request.getFullName().isBlank()) {
            user.setFullName(request.getFullName().trim());
        }
        if (request.getPhoneNumber() != null) {
            user.setPhoneNumber(request.getPhoneNumber().trim());
        }
        userRepository.save(user);

        MemberProfile profile = memberProfileRepository.findByUserId(user.getId())
                .orElseGet(() -> MemberProfile.builder().user(user).build());

        if (request.getAge() != null) profile.setAge(request.getAge());
        if (request.getGender() != null) profile.setGender(request.getGender());
        if (request.getHeight() != null) profile.setHeight(request.getHeight());
        if (request.getWeight() != null) profile.setWeight(request.getWeight());
        if (request.getFitnessGoal() != null) profile.setFitnessGoal(request.getFitnessGoal());
        if (request.getActivityLevel() != null) profile.setActivityLevel(request.getActivityLevel());

        if (profile.getWeight() != null && profile.getHeight() != null) {
            BmiResponse bmi = fitnessCalculationService.calculateBmi(profile.getWeight(), profile.getHeight());
            profile.setBmi(bmi.getBmi());
        }

        if (profile.getWeight() != null && profile.getHeight() != null
                && profile.getAge() != null && profile.getGender() != null) {
            CalorieEstimateResponse estimate = fitnessCalculationService.estimateDailyCalories(
                    profile.getWeight(),
                    profile.getHeight(),
                    profile.getAge(),
                    profile.getGender(),
                    profile.getActivityLevel(),
                    profile.getFitnessGoal()
            );
            profile.setDailyCalorieTarget(estimate.getDailyCalorieTarget());
        }

        MemberProfile saved = memberProfileRepository.save(profile);
        return toResponse(user, saved);
    }

    @Override
    @Transactional(readOnly = true)
    public BmiResponse getBmi(String email) {
        User user = findUserByEmail(email);
        MemberProfile profile = memberProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Member profile not found"));
        return fitnessCalculationService.calculateBmi(profile.getWeight(), profile.getHeight());
    }

    @Override
    @Transactional(readOnly = true)
    public CalorieEstimateResponse getCalorieEstimate(String email) {
        User user = findUserByEmail(email);
        MemberProfile profile = memberProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Member profile not found"));
        return fitnessCalculationService.estimateDailyCalories(
                profile.getWeight(),
                profile.getHeight(),
                profile.getAge(),
                profile.getGender(),
                profile.getActivityLevel(),
                profile.getFitnessGoal()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public MemberDashboardResponse getDashboard(String email) {
        User user = findUserByEmail(email);
        MemberProfile profile = memberProfileRepository.findByUserId(user.getId()).orElse(null);

        List<MemberWorkout> workouts = memberWorkoutRepository.findByMemberId(user.getId());
        long completedWorkouts = workouts.stream()
                .filter(w -> w.getStatus() == WorkoutStatus.COMPLETED)
                .count();

        int todayCalories = nutritionLogRepository.findByMemberIdAndLogDate(user.getId(), LocalDate.now())
                .stream()
                .mapToInt(NutritionLog::getCalories)
                .sum();

        long attendanceDays = attendanceRepository.findByMemberId(user.getId()).size();

        Membership activeMembership = membershipRepository.findByMemberId(user.getId()).stream()
                .filter(m -> m.getStatus() == MembershipStatus.ACTIVE)
                .findFirst()
                .orElse(null);

        return MemberDashboardResponse.builder()
                .currentWeight(profile != null ? profile.getWeight() : null)
                .currentBmi(profile != null ? profile.getBmi() : null)
                .bmiCategory(profile != null && profile.getBmi() != null
                        ? fitnessCalculationService.classifyBmi(profile.getBmi()) : null)
                .dailyCalorieTarget(profile != null ? profile.getDailyCalorieTarget() : null)
                .todayCaloriesConsumed(todayCalories)
                .assignedWorkoutsCount(workouts.size())
                .completedWorkoutsCount(completedWorkouts)
                .totalAttendanceDays(attendanceDays)
                .activeMembershipPlan(activeMembership != null ? activeMembership.getPlanName() : "None")
                .membershipStatus(activeMembership != null ? activeMembership.getStatus().name() : "NONE")
                .build();
    }

    private User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found"));
    }

    private MemberProfileResponse toResponse(User user, MemberProfile profile) {
        return MemberProfileResponse.builder()
                .id(profile.getId())
                .userId(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .active(user.isActive())
                .age(profile.getAge())
                .gender(profile.getGender())
                .height(profile.getHeight())
                .weight(profile.getWeight())
                .fitnessGoal(profile.getFitnessGoal())
                .activityLevel(profile.getActivityLevel())
                .bmi(profile.getBmi())
                .bmiCategory(profile.getBmi() != null ? fitnessCalculationService.classifyBmi(profile.getBmi()) : null)
                .dailyCalorieTarget(profile.getDailyCalorieTarget())
                .build();
    }
}
