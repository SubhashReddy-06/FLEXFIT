package com.flexfit.repository;

import com.flexfit.entity.NutritionPlan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NutritionPlanRepository extends JpaRepository<NutritionPlan, Long> {
    List<NutritionPlan> findByMemberId(Long memberId);
    List<NutritionPlan> findByTrainerId(Long trainerId);
}
