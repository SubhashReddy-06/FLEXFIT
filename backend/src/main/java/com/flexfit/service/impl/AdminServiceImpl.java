package com.flexfit.service.impl;

import com.flexfit.dto.*;
import com.flexfit.entity.Membership;
import com.flexfit.entity.TrainerProfile;
import com.flexfit.entity.User;
import com.flexfit.enums.MembershipStatus;
import com.flexfit.enums.Role;
import com.flexfit.exception.DuplicateResourceException;
import com.flexfit.exception.ResourceNotFoundException;
import com.flexfit.mapper.UserMapper;
import com.flexfit.repository.*;
import com.flexfit.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final UserRepository userRepository;
    private final TrainerProfileRepository trainerProfileRepository;
    private final MembershipRepository membershipRepository;
    private final WorkoutPlanRepository workoutPlanRepository;
    private final AttendanceRepository attendanceRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    @Override
    @Transactional(readOnly = true)
    public AdminDashboardResponse getDashboardSummary() {
        long totalMembers = userRepository.findByRole(Role.MEMBER).size();
        long totalTrainers = userRepository.findByRole(Role.TRAINER).size();

        List<Membership> allMemberships = membershipRepository.findAll();
        long activeMemberships = allMemberships.stream()
                .filter(m -> m.getStatus() == MembershipStatus.ACTIVE)
                .count();
        long expiredMemberships = allMemberships.stream()
                .filter(m -> m.getStatus() == MembershipStatus.EXPIRED)
                .count();
        BigDecimal totalRevenue = allMemberships.stream()
                .map(Membership::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long totalWorkoutPlans = workoutPlanRepository.count();
        long todayAttendance = attendanceRepository.findAll().stream()
                .filter(a -> LocalDate.now().equals(a.getAttendanceDate()))
                .count();

        return AdminDashboardResponse.builder()
                .totalMembers(totalMembers)
                .totalTrainers(totalTrainers)
                .activeMemberships(activeMemberships)
                .expiredMemberships(expiredMemberships)
                .totalRevenue(totalRevenue)
                .totalWorkoutPlans(totalWorkoutPlans)
                .todayAttendanceCount(todayAttendance)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserResponse> getAllMembers(Pageable pageable) {
        List<UserResponse> members = userRepository.findByRole(Role.MEMBER).stream()
                .map(userMapper::toResponse)
                .toList();
        return toPage(members, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserResponse> getAllTrainers(Pageable pageable) {
        List<UserResponse> trainers = userRepository.findByRole(Role.TRAINER).stream()
                .map(userMapper::toResponse)
                .toList();
        return toPage(trainers, pageable);
    }

    @Override
    @Transactional
    public UserResponse registerTrainer(RegisterRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new DuplicateResourceException("An account with this email already exists");
        }

        User trainer = User.builder()
                .fullName(request.getFullName().trim())
                .email(normalizedEmail)
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.TRAINER)
                .phoneNumber(request.getPhoneNumber())
                .active(true)
                .build();

        User saved = userRepository.save(trainer);
        trainerProfileRepository.save(TrainerProfile.builder().user(saved).build());
        return userMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public UserResponse toggleUserStatus(Long userId, boolean active) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        user.setActive(active);
        return userMapper.toResponse(userRepository.save(user));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<WorkoutPlanResponse> getAllWorkoutPlans(Pageable pageable) {
        return workoutPlanRepository.findAll(pageable).map(plan -> WorkoutPlanResponse.builder()
                .id(plan.getId())
                .title(plan.getTitle())
                .description(plan.getDescription())
                .difficulty(plan.getDifficulty())
                .duration(plan.getDuration())
                .trainerId(plan.getTrainer().getId())
                .trainerName(plan.getTrainer().getFullName())
                .createdAt(plan.getCreatedAt())
                .build());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AttendanceResponse> getAllAttendance(Pageable pageable) {
        return attendanceRepository.findAll(pageable).map(a -> AttendanceResponse.builder()
                .id(a.getId())
                .memberId(a.getMember().getId())
                .memberName(a.getMember().getFullName())
                .attendanceDate(a.getAttendanceDate())
                .checkInTime(a.getCheckInTime())
                .status(a.getStatus())
                .build());
    }

    private <T> Page<T> toPage(List<T> list, Pageable pageable) {
        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), list.size());
        if (start > list.size()) {
            return new PageImpl<>(List.of(), pageable, list.size());
        }
        return new PageImpl<>(list.subList(start, end), pageable, list.size());
    }
}
