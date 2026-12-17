package com.flexfit.repository;

import com.flexfit.entity.NutritionLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface NutritionLogRepository extends JpaRepository<NutritionLog, Long> {
    List<NutritionLog> findByMemberIdAndLogDate(Long memberId, LocalDate logDate);
    List<NutritionLog> findByMemberIdOrderByLogDateDesc(Long memberId);
}
