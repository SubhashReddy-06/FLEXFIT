package com.flexfit.repository;

import com.flexfit.entity.ProgressRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProgressRecordRepository extends JpaRepository<ProgressRecord, Long> {
    List<ProgressRecord> findByMemberIdOrderByRecordedDateDesc(Long memberId);
}
