package com.flexfit.repository;

import com.flexfit.entity.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
    List<Attendance> findByMemberId(Long memberId);
    Optional<Attendance> findByMemberIdAndAttendanceDate(Long memberId, LocalDate attendanceDate);
}
