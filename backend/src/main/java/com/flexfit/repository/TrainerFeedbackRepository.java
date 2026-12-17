package com.flexfit.repository;

import com.flexfit.entity.TrainerFeedback;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TrainerFeedbackRepository extends JpaRepository<TrainerFeedback, Long> {
    List<TrainerFeedback> findByTrainerId(Long trainerId);
    List<TrainerFeedback> findByMemberId(Long memberId);
}
