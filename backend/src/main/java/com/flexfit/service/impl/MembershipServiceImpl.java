package com.flexfit.service.impl;

import com.flexfit.dto.MembershipReportResponse;
import com.flexfit.dto.MembershipRequest;
import com.flexfit.dto.MembershipResponse;
import com.flexfit.entity.Membership;
import com.flexfit.entity.User;
import com.flexfit.enums.MembershipStatus;
import com.flexfit.exception.BadRequestException;
import com.flexfit.exception.ResourceNotFoundException;
import com.flexfit.repository.MembershipRepository;
import com.flexfit.repository.UserRepository;
import com.flexfit.service.MembershipService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MembershipServiceImpl implements MembershipService {

    private final MembershipRepository membershipRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public MembershipResponse createMembership(MembershipRequest request) {
        User member = userRepository.findById(request.getMemberId())
                .orElseThrow(() -> new ResourceNotFoundException("Member not found with id: " + request.getMemberId()));

        LocalDate startDate = request.getStartDate() != null ? request.getStartDate() : LocalDate.now();
        int months = request.getDurationMonths() != null ? request.getDurationMonths() : 1;
        LocalDate endDate = startDate.plusMonths(months);

        MembershipStatus status = endDate.isBefore(LocalDate.now())
                ? MembershipStatus.EXPIRED : MembershipStatus.ACTIVE;

        Membership membership = Membership.builder()
                .member(member)
                .planName(request.getPlanName())
                .startDate(startDate)
                .endDate(endDate)
                .amount(request.getAmount())
                .status(status)
                .build();

        return toResponse(membershipRepository.save(membership));
    }

    @Override
    @Transactional
    public MembershipResponse renewMembership(Long membershipId, Integer durationMonths) {
        if (durationMonths == null || durationMonths < 1) {
            throw new BadRequestException("Renewal duration must be at least 1 month");
        }
        Membership membership = membershipRepository.findById(membershipId)
                .orElseThrow(() -> new ResourceNotFoundException("Membership not found with id: " + membershipId));

        LocalDate baseDate = membership.getEndDate().isAfter(LocalDate.now())
                ? membership.getEndDate() : LocalDate.now();
        membership.setEndDate(baseDate.plusMonths(durationMonths));
        membership.setStatus(MembershipStatus.ACTIVE);

        return toResponse(membershipRepository.save(membership));
    }

    @Override
    @Transactional
    public MembershipResponse expireMembership(Long membershipId) {
        Membership membership = membershipRepository.findById(membershipId)
                .orElseThrow(() -> new ResourceNotFoundException("Membership not found with id: " + membershipId));
        membership.setStatus(MembershipStatus.EXPIRED);
        return toResponse(membershipRepository.save(membership));
    }

    @Override
    @Transactional(readOnly = true)
    public List<MembershipResponse> getMyMemberships(String memberEmail) {
        User member = userRepository.findByEmail(memberEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found"));
        return membershipRepository.findByMemberId(member.getId()).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MembershipResponse> getAllMemberships(Pageable pageable) {
        return membershipRepository.findAll(pageable).map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public MembershipReportResponse getMembershipReport() {
        List<Membership> all = membershipRepository.findAll();
        long active = all.stream().filter(m -> m.getStatus() == MembershipStatus.ACTIVE).count();
        long expired = all.stream().filter(m -> m.getStatus() == MembershipStatus.EXPIRED).count();
        long cancelled = all.stream().filter(m -> m.getStatus() == MembershipStatus.CANCELLED).count();
        BigDecimal revenue = all.stream().map(Membership::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);

        return MembershipReportResponse.builder()
                .totalMemberships(all.size())
                .activeMemberships(active)
                .expiredMemberships(expired)
                .cancelledMemberships(cancelled)
                .totalRecordedRevenue(revenue)
                .build();
    }

    private MembershipResponse toResponse(Membership m) {
        return MembershipResponse.builder()
                .id(m.getId())
                .memberId(m.getMember().getId())
                .memberName(m.getMember().getFullName())
                .planName(m.getPlanName())
                .startDate(m.getStartDate())
                .endDate(m.getEndDate())
                .amount(m.getAmount())
                .status(m.getStatus())
                .build();
    }
}
