package com.flexfit.repository;

import com.flexfit.entity.MemberWorkout;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MemberWorkoutRepository extends JpaRepository<MemberWorkout, Long> {
    List<MemberWorkout> findByMemberId(Long memberId);
}
