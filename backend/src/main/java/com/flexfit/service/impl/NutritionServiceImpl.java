package com.flexfit.service.impl;

import com.flexfit.dto.*;
import com.flexfit.entity.NutritionLog;
import com.flexfit.entity.NutritionPlan;
import com.flexfit.entity.User;
import com.flexfit.enums.Role;
import com.flexfit.exception.ResourceNotFoundException;
import com.flexfit.exception.UnauthorizedAccessException;
import com.flexfit.repository.NutritionLogRepository;
import com.flexfit.repository.NutritionPlanRepository;
import com.flexfit.repository.UserRepository;
import com.flexfit.service.NutritionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NutritionServiceImpl implements NutritionService {

    private final NutritionPlanRepository nutritionPlanRepository;
    private final NutritionLogRepository nutritionLogRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public NutritionPlanResponse createNutritionPlan(String trainerEmail, NutritionPlanRequest request) {
        User trainer = findUserByEmail(trainerEmail);
        User member = userRepository.findById(request.getMemberId())
                .orElseThrow(() -> new ResourceNotFoundException("Member not found with id: " + request.getMemberId()));

        NutritionPlan plan = NutritionPlan.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .dailyCalories(request.getDailyCalories())
                .protein(request.getProtein())
                .carbohydrates(request.getCarbohydrates())
                .fats(request.getFats())
                .member(member)
                .trainer(trainer)
                .build();

        return toPlanResponse(nutritionPlanRepository.save(plan));
    }

    @Override
    @Transactional
    public NutritionPlanResponse updateNutritionPlan(String trainerEmail, Long planId, NutritionPlanRequest request) {
        User actor = findUserByEmail(trainerEmail);
        NutritionPlan plan = nutritionPlanRepository.findById(planId)
                .orElseThrow(() -> new ResourceNotFoundException("Nutrition plan not found with id: " + planId));

        if (actor.getRole() != Role.ADMIN && !plan.getTrainer().getId().equals(actor.getId())) {
            throw new UnauthorizedAccessException("You do not have permission to update another trainer's nutrition plan");
        }

        plan.setTitle(request.getTitle());
        plan.setDescription(request.getDescription());
        plan.setDailyCalories(request.getDailyCalories());
        plan.setProtein(request.getProtein());
        plan.setCarbohydrates(request.getCarbohydrates());
        plan.setFats(request.getFats());
        return toPlanResponse(nutritionPlanRepository.save(plan));
    }

    @Override
    @Transactional(readOnly = true)
    public List<NutritionPlanResponse> getMyNutritionPlans(String memberEmail) {
        User member = findUserByEmail(memberEmail);
        return nutritionPlanRepository.findByMemberId(member.getId()).stream()
                .map(this::toPlanResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<NutritionPlanResponse> getTrainerNutritionPlans(String trainerEmail) {
        User trainer = findUserByEmail(trainerEmail);
        return nutritionPlanRepository.findByTrainerId(trainer.getId()).stream()
                .map(this::toPlanResponse)
                .toList();
    }

    @Override
    @Transactional
    public NutritionLogResponse logNutrition(String memberEmail, NutritionLogRequest request) {
        User member = findUserByEmail(memberEmail);
        NutritionLog log = NutritionLog.builder()
                .member(member)
                .logDate(request.getLogDate() != null ? request.getLogDate() : LocalDate.now())
                .mealName(request.getMealName())
                .calories(request.getCalories())
                .protein(request.getProtein() != null ? request.getProtein() : 0.0)
                .carbohydrates(request.getCarbohydrates() != null ? request.getCarbohydrates() : 0.0)
                .fats(request.getFats() != null ? request.getFats() : 0.0)
                .build();

        return toLogResponse(nutritionLogRepository.save(log));
    }

    @Override
    @Transactional(readOnly = true)
    public DailyNutritionSummaryResponse getDailySummary(String memberEmail, LocalDate date) {
        User member = findUserByEmail(memberEmail);
        LocalDate targetDate = date != null ? date : LocalDate.now();
        List<NutritionLog> logs = nutritionLogRepository.findByMemberIdAndLogDate(member.getId(), targetDate);

        int totalCalories = logs.stream().mapToInt(NutritionLog::getCalories).sum();
        double totalProtein = logs.stream().mapToDouble(l -> l.getProtein() != null ? l.getProtein() : 0.0).sum();
        double totalCarbs = logs.stream().mapToDouble(l -> l.getCarbohydrates() != null ? l.getCarbohydrates() : 0.0).sum();
        double totalFats = logs.stream().mapToDouble(l -> l.getFats() != null ? l.getFats() : 0.0).sum();

        NutritionPlan latestPlan = nutritionPlanRepository.findByMemberId(member.getId()).stream()
                .reduce((first, second) -> second)
                .orElse(null);

        Integer targetCalories = latestPlan != null ? latestPlan.getDailyCalories() : null;
        Integer remainingCalories = targetCalories != null ? (targetCalories - totalCalories) : null;

        return DailyNutritionSummaryResponse.builder()
                .date(targetDate)
                .totalCaloriesConsumed(totalCalories)
                .totalProteinConsumed(totalProtein)
                .totalCarbsConsumed(totalCarbs)
                .totalFatsConsumed(totalFats)
                .targetCalories(targetCalories)
                .targetProtein(latestPlan != null ? latestPlan.getProtein() : null)
                .targetCarbs(latestPlan != null ? latestPlan.getCarbohydrates() : null)
                .targetFats(latestPlan != null ? latestPlan.getFats() : null)
                .remainingCalories(remainingCalories)
                .logs(logs.stream().map(this::toLogResponse).toList())
                .build();
    }

    private User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private NutritionPlanResponse toPlanResponse(NutritionPlan plan) {
        return NutritionPlanResponse.builder()
                .id(plan.getId())
                .title(plan.getTitle())
                .description(plan.getDescription())
                .dailyCalories(plan.getDailyCalories())
                .protein(plan.getProtein())
                .carbohydrates(plan.getCarbohydrates())
                .fats(plan.getFats())
                .memberId(plan.getMember().getId())
                .memberName(plan.getMember().getFullName())
                .trainerId(plan.getTrainer().getId())
                .trainerName(plan.getTrainer().getFullName())
                .build();
    }

    private NutritionLogResponse toLogResponse(NutritionLog log) {
        return NutritionLogResponse.builder()
                .id(log.getId())
                .memberId(log.getMember().getId())
                .logDate(log.getLogDate())
                .mealName(log.getMealName())
                .calories(log.getCalories())
                .protein(log.getProtein())
                .carbohydrates(log.getCarbohydrates())
                .fats(log.getFats())
                .build();
    }
}
