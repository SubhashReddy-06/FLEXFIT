package com.flexfit.service.impl;

import com.flexfit.dto.AttendanceRequest;
import com.flexfit.dto.AttendanceResponse;
import com.flexfit.dto.AttendanceStatsResponse;
import com.flexfit.entity.Attendance;
import com.flexfit.entity.User;
import com.flexfit.enums.AttendanceStatus;
import com.flexfit.exception.DuplicateResourceException;
import com.flexfit.exception.ResourceNotFoundException;
import com.flexfit.repository.AttendanceRepository;
import com.flexfit.repository.UserRepository;
import com.flexfit.service.AttendanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AttendanceServiceImpl implements AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public AttendanceResponse checkIn(String memberEmail, AttendanceRequest request) {
        User member = userRepository.findByEmail(memberEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found"));

        LocalDate date = request != null && request.getAttendanceDate() != null
                ? request.getAttendanceDate() : LocalDate.now();

        if (attendanceRepository.findByMemberIdAndAttendanceDate(member.getId(), date).isPresent()) {
            throw new DuplicateResourceException("Attendance already recorded for date: " + date);
        }

        AttendanceStatus status = request != null && request.getStatus() != null
                ? request.getStatus() : AttendanceStatus.PRESENT;

        Attendance attendance = Attendance.builder()
                .member(member)
                .attendanceDate(date)
                .checkInTime(LocalTime.now())
                .status(status)
                .build();

        return toResponse(attendanceRepository.save(attendance));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceResponse> getMyAttendance(String memberEmail) {
        User member = userRepository.findByEmail(memberEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found"));
        return attendanceRepository.findByMemberId(member.getId()).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceResponse> getMemberAttendance(Long memberId) {
        if (!userRepository.existsById(memberId)) {
            throw new ResourceNotFoundException("Member not found with id: " + memberId);
        }
        return attendanceRepository.findByMemberId(memberId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AttendanceStatsResponse getDailyStats(LocalDate date) {
        LocalDate targetDate = date != null ? date : LocalDate.now();
        List<Attendance> records = attendanceRepository.findAll().stream()
                .filter(a -> targetDate.equals(a.getAttendanceDate()))
                .toList();

        long present = records.stream().filter(a -> a.getStatus() == AttendanceStatus.PRESENT).count();
        long late = records.stream().filter(a -> a.getStatus() == AttendanceStatus.LATE).count();
        long absent = records.stream().filter(a -> a.getStatus() == AttendanceStatus.ABSENT).count();

        return AttendanceStatsResponse.builder()
                .date(targetDate)
                .totalPresent(present)
                .totalLate(late)
                .totalAbsent(absent)
                .totalRecords(records.size())
                .build();
    }

    private AttendanceResponse toResponse(Attendance a) {
        return AttendanceResponse.builder()
                .id(a.getId())
                .memberId(a.getMember().getId())
                .memberName(a.getMember().getFullName())
                .attendanceDate(a.getAttendanceDate())
                .checkInTime(a.getCheckInTime())
                .status(a.getStatus())
                .build();
    }
}
